<?php

namespace App\Services\Sms;

interface SmsGateway
{
    public function send(string $recipientNumber, string $message): void;
}
