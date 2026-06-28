<?php

namespace App\Services\Sms;

use App\Models\MaintenanceRequest;
use App\Models\SmsLog;
use App\Models\User;
use Throwable;

class SmsNotificationService
{
    public function __construct(
        private readonly SmsMessageTemplates $templates,
        private readonly SmsGateway $gateway,
    ) {
    }

    public function notifyRole(MaintenanceRequest $maintenanceRequest, string $eventType, string $roleName): void
    {
        $users = User::query()
            ->whereHas('role', fn ($query) => $query->where('name', $roleName))
            ->where('status', 'active')
            ->whereNotNull('contact_number')
            ->orderBy('id')
            ->get();

        $this->notifyUsers($maintenanceRequest, $eventType, $users);
    }

    /**
     * @param iterable<User|null> $users
     */
    public function notifyUsers(MaintenanceRequest $maintenanceRequest, string $eventType, iterable $users): void
    {
        foreach ($users as $user) {
            if ($user === null || blank($user->contact_number)) {
                continue;
            }

            $this->notifyNumber($maintenanceRequest, $eventType, $user->contact_number);
        }
    }

    private function notifyNumber(MaintenanceRequest $maintenanceRequest, string $eventType, string $recipientNumber): void
    {
        $message = $this->templates->messageFor($eventType, $maintenanceRequest);
        $sendingStatus = 'logged';

        try {
            $this->gateway->send($recipientNumber, $message);
        } catch (Throwable) {
            $sendingStatus = 'failed';
        }

        try {
            SmsLog::query()->create([
                'request_id' => $maintenanceRequest->id,
                'recipient_number' => $recipientNumber,
                'message' => $message,
                'event_type' => $eventType,
                'sending_status' => $sendingStatus,
            ]);
        } catch (Throwable) {
            // SMS logging must not block the maintenance workflow.
        }
    }
}
