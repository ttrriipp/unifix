<?php

namespace App\Services\Sms;

use App\Models\MaintenanceRequest;

class SmsMessageTemplates
{
    public function messageFor(string $eventType, MaintenanceRequest $maintenanceRequest): string
    {
        $requestNumber = $maintenanceRequest->request_number;
        $category = $maintenanceRequest->category?->name ?? "Category {$maintenanceRequest->category_id}";
        $location = trim("{$maintenanceRequest->location_building} / {$maintenanceRequest->room_area}", ' /');
        $schedule = $maintenanceRequest->scheduled_at?->format('F j, Y g:i A') ?? 'the assigned schedule';

        return match ($eventType) {
            'request_submitted' => "BPSU Maintenance: Request {$requestNumber} was submitted. Category: {$category}. Location: {$location}.",
            'request_emergency' => "BPSU Maintenance: Emergency request {$requestNumber} needs priority assessment. Category: {$category}. Location: {$location}.",
            'request_scheduled' => "BPSU Maintenance: Request {$requestNumber} has been scheduled on {$schedule}. Category: {$category}.",
            'request_in_progress' => "BPSU Maintenance: Request {$requestNumber} is now in progress. Location: {$location}.",
            'request_completed' => "BPSU Maintenance: Request {$requestNumber} is completed and ready for PIC confirmation.",
            'request_confirmed' => "BPSU Maintenance: Request {$requestNumber} has been confirmed and closed.",
            default => "BPSU Maintenance: Request {$requestNumber} status updated to {$maintenanceRequest->current_status}.",
        };
    }
}
