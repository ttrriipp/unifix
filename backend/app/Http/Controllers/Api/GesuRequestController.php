<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\MaintenanceRequest;
use App\Models\RequestStatusLog;
use App\Models\User;
use App\Services\Sms\SmsNotificationService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;

class GesuRequestController extends Controller
{
    public function __construct(private readonly SmsNotificationService $smsNotifications)
    {
    }

    public function queue()
    {
        $requests = MaintenanceRequest::query()
            ->with(['office', 'category', 'requestedBy'])
            ->whereIn('current_status', ['submitted', 'received', 'assessed', 'reopened'])
            ->orderByRaw("
                CASE COALESCE(priority_level, urgency_level)
                    WHEN 'emergency' THEN 1
                    WHEN 'high' THEN 2
                    WHEN 'normal' THEN 3
                    WHEN 'low' THEN 4
                    ELSE 5
                END
            ")
            ->orderBy('created_at')
            ->get();

        return response()->json([
            'data' => $requests->map(fn (MaintenanceRequest $maintenanceRequest): array => $this->requestPayload($maintenanceRequest)),
        ]);
    }

    public function personnel(Request $request)
    {
        $query = User::query()
            ->with('office')
            ->where('status', 'active')
            ->whereHas('role', fn ($q) => $q->where('name', 'personnel'));

        if ($request->filled('office_id')) {
            $officeId = (int) $request->input('office_id');
            $query->whereHas('servedOffices', fn ($q) => $q->where('offices.id', $officeId));
        }

        $personnel = $query->orderBy('name')->get();

        return response()->json([
            'data' => $personnel->map(fn (User $user): array => [
                'id' => $user->id,
                'name' => $user->name,
                'office' => $user->office?->name,
                'contact_number' => $user->contact_number,
                'specialization' => $user->specialization,
            ]),
        ]);
    }

    public function receive(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        abort_if($maintenanceRequest->current_status !== 'submitted', 422, 'Only submitted requests can be marked received.');

        $data = $request->validate([
            'remarks' => ['nullable', 'string'],
        ]);

        $oldStatus = $maintenanceRequest->current_status;

        DB::transaction(function () use ($maintenanceRequest, $oldStatus, $data, $request): void {
            $maintenanceRequest->current_status = 'received';
            $maintenanceRequest->save();

            $this->logStatusChange(
                maintenanceRequest: $maintenanceRequest,
                oldStatus: $oldStatus,
                newStatus: 'received',
                remarks: $data['remarks'] ?? 'Request received by GESU.',
                userId: $request->user()->id,
            );
        });

        return response()->json([
            'data' => $this->requestPayload($maintenanceRequest->fresh(['office', 'category', 'requestedBy'])),
        ]);
    }

    public function assess(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        abort_if(! in_array($maintenanceRequest->current_status, ['received', 'reopened']), 422, 'Only received or reopened requests can be assessed.');

        $data = $request->validate([
            'priority_level' => ['required', Rule::in(['low', 'normal', 'high', 'emergency'])],
            'assessment_remarks' => ['required', 'string'],
        ]);

        $oldStatus = $maintenanceRequest->current_status;

        DB::transaction(function () use ($maintenanceRequest, $data, $oldStatus, $request): void {
            $maintenanceRequest->fill([
                'priority_level' => $data['priority_level'],
                'assessment_remarks' => $data['assessment_remarks'],
                'current_status' => 'assessed',
            ]);
            $maintenanceRequest->save();

            $this->logStatusChange(
                maintenanceRequest: $maintenanceRequest,
                oldStatus: $oldStatus,
                newStatus: 'assessed',
                remarks: $data['assessment_remarks'],
                userId: $request->user()->id,
            );
        });

        return response()->json([
            'data' => $this->requestPayload($maintenanceRequest->fresh(['office', 'category', 'requestedBy'])),
        ]);
    }

    public function schedule(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        abort_if(! in_array($maintenanceRequest->current_status, ['assessed', 'reopened']), 422, 'Only assessed or reopened requests can be scheduled.');

        $data = $request->validate([
            'assigned_to_user_id' => ['required', 'integer'],
            'scheduled_at' => ['required', 'date', 'after_or_equal:today'],
            'schedule_remarks' => ['nullable', 'string'],
        ]);

        $personnel = User::query()
            ->whereKey($data['assigned_to_user_id'])
            ->where('status', 'active')
            ->whereHas('role', fn ($query) => $query->where('name', 'personnel'))
            ->first();

        abort_if($personnel === null, 422, 'Assigned user must be an active maintenance personnel account.');

        $oldStatus = $maintenanceRequest->current_status;

        DB::transaction(function () use ($maintenanceRequest, $data, $oldStatus, $request, $personnel): void {
            $maintenanceRequest->fill([
                'assigned_to_user_id' => $personnel->id,
                'scheduled_at' => $data['scheduled_at'],
                'current_status' => 'scheduled',
            ]);
            $maintenanceRequest->save();

            $this->logStatusChange(
                maintenanceRequest: $maintenanceRequest,
                oldStatus: $oldStatus,
                newStatus: 'scheduled',
                remarks: $data['schedule_remarks'] ?? 'Request scheduled and assigned.',
                userId: $request->user()->id,
            );

            $this->smsNotifications->notifyUsers(
                $maintenanceRequest->fresh(['category', 'requestedBy', 'assignedTo']),
                'request_scheduled',
                [$personnel, $maintenanceRequest->requestedBy],
            );
        });

        return response()->json([
            'data' => $this->requestPayload($maintenanceRequest->fresh(['office', 'category', 'requestedBy', 'assignedTo'])),
        ]);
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
    private function requestPayload(MaintenanceRequest $maintenanceRequest): array
    {
        return [
            'id' => $maintenanceRequest->id,
            'request_number' => $maintenanceRequest->request_number,
            'office_id' => $maintenanceRequest->office_id,
            'office' => $maintenanceRequest->office?->name,
            'category' => $maintenanceRequest->category?->name,
            'requested_by' => $maintenanceRequest->requestedBy?->name,
            'location_building' => $maintenanceRequest->location_building,
            'room_area' => $maintenanceRequest->room_area,
            'description' => $maintenanceRequest->description,
            'urgency_level' => $maintenanceRequest->urgency_level,
            'priority_level' => $maintenanceRequest->priority_level,
            'current_status' => $maintenanceRequest->current_status,
            'assessment_remarks' => $maintenanceRequest->assessment_remarks,
            'assigned_to_id' => $maintenanceRequest->assignedTo?->id,
            'assigned_to_name' => $maintenanceRequest->assignedTo?->name,
            'scheduled_at' => $maintenanceRequest->scheduled_at?->toISOString(),
            'created_at' => $maintenanceRequest->created_at?->toISOString(),
            'photo_path' => $maintenanceRequest->photo_path,
        ];
    }
}
