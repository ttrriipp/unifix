<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Feedback;
use App\Models\MaintenanceRequest;
use App\Models\RequestStatusLog;
use App\Services\Sms\SmsNotificationService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class PicFeedbackController extends Controller
{
    public function __construct(private readonly SmsNotificationService $smsNotifications)
    {
    }

    public function confirm(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        $this->authorizeRequester($request, $maintenanceRequest);
        abort_if($maintenanceRequest->current_status !== 'completed', 422, 'Only completed requests can be confirmed.');

        $data = $request->validate([
            'rating' => ['required', 'integer', 'min:1', 'max:5'],
            'remarks' => ['nullable', 'string'],
        ]);

        $feedback = $this->saveFeedbackAndStatus(
            request: $request,
            maintenanceRequest: $maintenanceRequest,
            isSatisfactory: true,
            rating: $data['rating'],
            remarks: $data['remarks'] ?? null,
            newStatus: 'confirmed',
            defaultRemarks: 'Completion confirmed by PIC.',
        );

        return response()->json([
            'data' => $this->feedbackPayload($maintenanceRequest->fresh(), $feedback),
        ]);
    }

    public function reopen(Request $request, MaintenanceRequest $maintenanceRequest)
    {
        $this->authorizeRequester($request, $maintenanceRequest);
        abort_if($maintenanceRequest->current_status !== 'completed', 422, 'Only completed requests can be reopened.');

        $data = $request->validate([
            'rating' => ['nullable', 'integer', 'min:1', 'max:5'],
            'remarks' => ['required', 'string'],
        ]);

        $feedback = $this->saveFeedbackAndStatus(
            request: $request,
            maintenanceRequest: $maintenanceRequest,
            isSatisfactory: false,
            rating: $data['rating'] ?? null,
            remarks: $data['remarks'],
            newStatus: 'reopened',
            defaultRemarks: $data['remarks'],
        );

        return response()->json([
            'data' => $this->feedbackPayload($maintenanceRequest->fresh(), $feedback),
        ]);
    }

    private function authorizeRequester(Request $request, MaintenanceRequest $maintenanceRequest): void
    {
        abort_if($maintenanceRequest->requested_by_user_id !== $request->user()->id, 404);
    }

    private function saveFeedbackAndStatus(
        Request $request,
        MaintenanceRequest $maintenanceRequest,
        bool $isSatisfactory,
        ?int $rating,
        ?string $remarks,
        string $newStatus,
        string $defaultRemarks,
    ): Feedback {
        return DB::transaction(function () use (
            $request,
            $maintenanceRequest,
            $isSatisfactory,
            $rating,
            $remarks,
            $newStatus,
            $defaultRemarks,
        ): Feedback {
            $oldStatus = $maintenanceRequest->current_status;

            Feedback::query()
                ->where('request_id', $maintenanceRequest->id)
                ->delete();

            $feedback = Feedback::query()->create([
                'request_id' => $maintenanceRequest->id,
                'confirmed_by_user_id' => $request->user()->id,
                'is_satisfactory' => $isSatisfactory,
                'rating' => $rating,
                'remarks' => $remarks,
            ]);

            $maintenanceRequest->current_status = $newStatus;
            $maintenanceRequest->save();

            RequestStatusLog::query()->create([
                'request_id' => $maintenanceRequest->id,
                'old_status' => $oldStatus,
                'new_status' => $newStatus,
                'remarks' => $remarks ?? $defaultRemarks,
                'updated_by_user_id' => $request->user()->id,
            ]);

            if ($newStatus === 'confirmed') {
                $this->smsNotifications->notifyUsers(
                    $maintenanceRequest->fresh(['category', 'assignedTo']),
                    'request_confirmed',
                    [$maintenanceRequest->assignedTo],
                );
            }

            return $feedback;
        });
    }

    private function feedbackPayload(MaintenanceRequest $maintenanceRequest, Feedback $feedback): array
    {
        return [
            'id' => $maintenanceRequest->id,
            'request_number' => $maintenanceRequest->request_number,
            'current_status' => $maintenanceRequest->current_status,
            'feedback' => [
                'is_satisfactory' => $feedback->is_satisfactory,
                'rating' => $feedback->rating,
                'remarks' => $feedback->remarks,
            ],
        ];
    }
}
