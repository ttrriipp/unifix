<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\MaintenanceRequest;
use App\Models\MaterialUsed;
use App\Models\RequestStatusLog;
use App\Models\WorkUpdate;
use App\Services\Sms\SmsNotificationService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class PersonnelTaskController extends Controller
{
    public function __construct(private readonly SmsNotificationService $smsNotifications)
    {
    }

    public function index(Request $request)
    {
        $tasks = MaintenanceRequest::query()
            ->with(['office', 'category'])
            ->where('assigned_to_user_id', $request->user()->id)
            ->whereIn('current_status', ['scheduled', 'in_progress'])
            ->orderBy('scheduled_at')
            ->get();

        return response()->json([
            'data' => $tasks->map(fn (MaintenanceRequest $maintenanceRequest): array => [
                'id' => $maintenanceRequest->id,
                'request_number' => $maintenanceRequest->request_number,
                'office' => $maintenanceRequest->office?->name,
                'category' => $maintenanceRequest->category?->name,
                'location_building' => $maintenanceRequest->location_building,
                'room_area' => $maintenanceRequest->room_area,
                'description' => $maintenanceRequest->description,
                'priority_level' => $maintenanceRequest->priority_level,
                'current_status' => $maintenanceRequest->current_status,
                'scheduled_at' => $maintenanceRequest->scheduled_at?->toISOString(),
            ]),
        ]);
    }

    public function start(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        $this->authorizeAssignedTask($request, $maintenanceRequest);
        abort_if($maintenanceRequest->current_status !== 'scheduled', 422, 'Only scheduled tasks can be started.');

        $data = $request->validate([
            'remarks' => ['nullable', 'string'],
        ]);

        DB::transaction(function () use ($maintenanceRequest, $request, $data): void {
            $oldStatus = $maintenanceRequest->current_status;
            $maintenanceRequest->current_status = 'in_progress';
            $maintenanceRequest->save();

            WorkUpdate::query()->create([
                'request_id' => $maintenanceRequest->id,
                'personnel_user_id' => $request->user()->id,
                'start_time' => now(),
                'remarks' => $data['remarks'] ?? 'Work started.',
            ]);

            $this->logStatusChange(
                maintenanceRequest: $maintenanceRequest,
                oldStatus: $oldStatus,
                newStatus: 'in_progress',
                remarks: $data['remarks'] ?? 'Work started.',
                userId: $request->user()->id,
            );

            $this->smsNotifications->notifyUsers(
                $maintenanceRequest->fresh(['category', 'requestedBy']),
                'request_in_progress',
                [$maintenanceRequest->requestedBy],
            );
        });

        return response()->json([
            'data' => $this->taskPayload($maintenanceRequest->fresh(['office', 'category'])),
        ]);
    }

    public function storeWorkUpdate(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        $this->authorizeAssignedTask($request, $maintenanceRequest);
        abort_if($maintenanceRequest->current_status !== 'in_progress', 422, 'Work updates can be added only to in-progress tasks.');

        $data = $request->validate([
            'action_taken' => ['required', 'string'],
            'remarks' => ['nullable', 'string'],
            'materials' => ['nullable', 'array'],
            'materials.*.material_name' => ['required_with:materials', 'string'],
            'materials.*.quantity' => ['required_with:materials', 'numeric', 'min:0.01'],
            'materials.*.unit' => ['required_with:materials', 'string'],
            'materials.*.remarks' => ['nullable', 'string'],
        ]);

        $workUpdate = DB::transaction(function () use ($maintenanceRequest, $request, $data): WorkUpdate {
            $workUpdate = WorkUpdate::query()->create([
                'request_id' => $maintenanceRequest->id,
                'personnel_user_id' => $request->user()->id,
                'action_taken' => $data['action_taken'],
                'remarks' => $data['remarks'] ?? null,
            ]);

            foreach ($data['materials'] ?? [] as $material) {
                MaterialUsed::query()->create([
                    'request_id' => $maintenanceRequest->id,
                    'material_name' => $material['material_name'],
                    'quantity' => $material['quantity'],
                    'unit' => $material['unit'],
                    'remarks' => $material['remarks'] ?? null,
                ]);
            }

            return $workUpdate;
        });

        return response()->json([
            'data' => [
                'id' => $workUpdate->id,
                'action_taken' => $workUpdate->action_taken,
                'remarks' => $workUpdate->remarks,
            ],
        ], 201);
    }

    public function complete(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        $this->authorizeAssignedTask($request, $maintenanceRequest);
        abort_if($maintenanceRequest->current_status !== 'in_progress', 422, 'Only in-progress tasks can be completed.');

        $hasActionDetails = $maintenanceRequest->workUpdates()
            ->whereNotNull('action_taken')
            ->where('action_taken', '!=', '')
            ->exists();
        abort_if(! $hasActionDetails, 422, 'Action taken is required before completing a task.');

        $data = $request->validate([
            'remarks' => ['nullable', 'string'],
        ]);

        DB::transaction(function () use ($maintenanceRequest, $request, $data): void {
            $oldStatus = $maintenanceRequest->current_status;
            $maintenanceRequest->current_status = 'completed';
            $maintenanceRequest->completion_date = now();
            $maintenanceRequest->save();

            $this->logStatusChange(
                maintenanceRequest: $maintenanceRequest,
                oldStatus: $oldStatus,
                newStatus: 'completed',
                remarks: $data['remarks'] ?? 'Work completed.',
                userId: $request->user()->id,
            );

            $this->smsNotifications->notifyUsers(
                $maintenanceRequest->fresh(['category', 'requestedBy']),
                'request_completed',
                [$maintenanceRequest->requestedBy],
            );
        });

        return response()->json([
            'data' => $this->taskPayload($maintenanceRequest->fresh(['office', 'category'])),
        ]);
    }

    private function authorizeAssignedTask(Request $request, MaintenanceRequest $maintenanceRequest): void
    {
        abort_if($maintenanceRequest->assigned_to_user_id !== $request->user()->id, 404);
    }

    private function logStatusChange(
        MaintenanceRequest $maintenanceRequest,
        string $oldStatus,
        string $newStatus,
        string $remarks,
        int $userId,
    ): void {
        RequestStatusLog::query()->create([
            'request_id' => $maintenanceRequest->id,
            'old_status' => $oldStatus,
            'new_status' => $newStatus,
            'remarks' => $remarks,
            'updated_by_user_id' => $userId,
        ]);
    }

    /**
     * @return array<string, mixed>
     */
    private function taskPayload(MaintenanceRequest $maintenanceRequest): array
    {
        return [
            'id' => $maintenanceRequest->id,
            'request_number' => $maintenanceRequest->request_number,
            'office' => $maintenanceRequest->office?->name,
            'category' => $maintenanceRequest->category?->name,
            'location_building' => $maintenanceRequest->location_building,
            'room_area' => $maintenanceRequest->room_area,
            'description' => $maintenanceRequest->description,
            'priority_level' => $maintenanceRequest->priority_level,
            'current_status' => $maintenanceRequest->current_status,
            'scheduled_at' => $maintenanceRequest->scheduled_at?->toISOString(),
            'completion_date' => $maintenanceRequest->completion_date?->toISOString(),
            'photo_path' => $maintenanceRequest->photo_path,
        ];
    }
}
