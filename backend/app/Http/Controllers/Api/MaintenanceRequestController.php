<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\MaintenanceRequest;
use App\Models\RequestStatusLog;
use App\Models\SmsLog;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;

class MaintenanceRequestController extends Controller
{
    public function index(Request $request)
    {
        $requests = MaintenanceRequest::query()
            ->where('requested_by_user_id', $request->user()->id)
            ->orderByDesc('created_at')
            ->get();

        return response()->json([
            'data' => $requests->map(fn (MaintenanceRequest $maintenanceRequest): array => $this->requestPayload($maintenanceRequest)),
        ]);
    }

    public function store(Request $request)
    {
        $user = $request->user();

        $data = $request->validate([
            'office_id' => [
                'required',
                Rule::exists('offices', 'id')->where('status', 'active'),
            ],
            'category_id' => [
                'required',
                Rule::exists('categories', 'id')->where('status', 'active'),
            ],
            'location_building' => ['required', 'string', 'max:255'],
            'room_area' => ['required', 'string', 'max:255'],
            'description' => ['required', 'string'],
            'urgency_level' => ['required', Rule::in(['low', 'normal', 'high', 'emergency'])],
            'preferred_schedule' => ['nullable', 'date'],
            'contact_person' => ['required', 'string', 'max:255'],
            'contact_number' => ['required', 'string', 'max:255'],
            'photo_path' => ['nullable', 'string', 'max:255'],
            'additional_remarks' => ['nullable', 'string'],
        ]);

        $maintenanceRequest = DB::transaction(function () use ($data, $user): MaintenanceRequest {
            $maintenanceRequest = MaintenanceRequest::query()->create([
                ...$data,
                'request_number' => $this->nextRequestNumber(),
                'requested_by_user_id' => $user->id,
                'current_status' => 'submitted',
            ]);

            RequestStatusLog::query()->create([
                'request_id' => $maintenanceRequest->id,
                'old_status' => null,
                'new_status' => 'submitted',
                'remarks' => 'Request submitted by PIC.',
                'updated_by_user_id' => $user->id,
            ]);

            $this->logSubmittedSms($maintenanceRequest);

            return $maintenanceRequest;
        });

        return response()->json([
            'data' => $this->requestPayload($maintenanceRequest),
        ], 201);
    }

    private function nextRequestNumber(): string
    {
        $year = now()->format('Y');
        $sequence = MaintenanceRequest::query()
            ->where('request_number', 'like', "MR-{$year}-%")
            ->count() + 1;

        return sprintf('MR-%s-%04d', $year, $sequence);
    }

    private function logSubmittedSms(MaintenanceRequest $maintenanceRequest): void
    {
        User::query()
            ->whereHas('role', fn ($query) => $query->where('name', 'gesu'))
            ->where('status', 'active')
            ->whereNotNull('contact_number')
            ->orderBy('id')
            ->get()
            ->each(function (User $gesuUser) use ($maintenanceRequest): void {
                SmsLog::query()->create([
                    'request_id' => $maintenanceRequest->id,
                    'recipient_number' => $gesuUser->contact_number,
                    'message' => "BPSU Maintenance: Request {$maintenanceRequest->request_number} was submitted. Category ID: {$maintenanceRequest->category_id}.",
                    'event_type' => 'request_submitted',
                    'sending_status' => 'logged',
                ]);
            });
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
            'requested_by_user_id' => $maintenanceRequest->requested_by_user_id,
            'category_id' => $maintenanceRequest->category_id,
            'location_building' => $maintenanceRequest->location_building,
            'room_area' => $maintenanceRequest->room_area,
            'description' => $maintenanceRequest->description,
            'urgency_level' => $maintenanceRequest->urgency_level,
            'current_status' => $maintenanceRequest->current_status,
            'photo_path' => $maintenanceRequest->photo_path,
            'preferred_schedule' => $maintenanceRequest->preferred_schedule?->toISOString(),
            'completion_date' => $maintenanceRequest->completion_date?->toISOString(),
            'contact_person' => $maintenanceRequest->contact_person,
            'contact_number' => $maintenanceRequest->contact_number,
            'additional_remarks' => $maintenanceRequest->additional_remarks,
        ];
    }
}
