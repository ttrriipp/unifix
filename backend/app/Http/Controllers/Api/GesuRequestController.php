<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\MaintenanceRequest;
use App\Models\RequestStatusLog;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;

class GesuRequestController extends Controller
{
    public function queue()
    {
        $requests = MaintenanceRequest::query()
            ->with(['office', 'category', 'requestedBy'])
            ->whereIn('current_status', ['submitted', 'received', 'assessed'])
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
        abort_if($maintenanceRequest->current_status !== 'received', 422, 'Only received requests can be assessed.');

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
            'created_at' => $maintenanceRequest->created_at?->toISOString(),
        ];
    }
}
