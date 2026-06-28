<?php

namespace App\Services\Sms;

class LogOnlySmsGateway implements SmsGateway
{
    public function send(string $recipientNumber, string $message): void
    {
        // MVP driver: notification attempts are recorded in sms_logs only.
    }
}
