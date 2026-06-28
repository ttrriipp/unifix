<?php

use App\Models\MaintenanceRequest;
use App\Models\User;
use App\Services\Sms\SmsGateway;
use App\Services\Sms\SmsMessageTemplates;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createSmsNotificationUser(string $roleName, array $attributes = []): User
{
    $now = now();

    $roleId = DB::table('roles')->where('name', $roleName)->value('id');
    if ($roleId === null) {
        $roleId = DB::table('roles')->insertGetId([
            'name' => $roleName,
            'description' => ucfirst($roleName).' role',
            'created_at' => $now,
            'updated_at' => $now,
        ]);
    }

    $officeId = DB::table('offices')->insertGetId([
        'name' => ucfirst($roleName).' SMS Office '.($attributes['username'] ?? uniqid()),
        'building' => 'Main Campus',
        'contact_person' => ucfirst($roleName).' Contact',
        'contact_number' => '09000000000',
        'status' => 'active',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    return User::factory()->create([
        'employee_id' => strtoupper($roleName).'-SMS-001',
        'username' => $roleName.'-sms',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

function createSmsNotificationCategory(string $name = 'Electrical'): int
{
    return DB::table('categories')->insertGetId([
        'name' => $name,
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
}

function createSmsNotificationRequest(
    User $pic,
    int $categoryId,
    array $attributes = [],
): int {
    return DB::table('maintenance_requests')->insertGetId([
        'request_number' => $attributes['request_number'] ?? 'MR-2026-SMS-001',
        'office_id' => $pic->office_id,
        'requested_by_user_id' => $pic->id,
        'category_id' => $categoryId,
        'location_building' => 'CEA Building',
        'room_area' => 'Room 201',
        'description' => 'Light fixture is flickering.',
        'urgency_level' => $attributes['urgency_level'] ?? 'normal',
        'priority_level' => $attributes['priority_level'] ?? 'high',
        'current_status' => $attributes['current_status'] ?? 'assessed',
        'contact_person' => 'Office PIC',
        'contact_number' => '09170000001',
        'assessment_remarks' => 'Ready for maintenance work.',
        'assigned_to_user_id' => $attributes['assigned_to_user_id'] ?? null,
        'scheduled_at' => $attributes['scheduled_at'] ?? null,
        'completion_date' => $attributes['completion_date'] ?? null,
        'created_at' => now(),
        'updated_at' => now(),
    ]);
}

test('sms templates exist for all mvp notification events', function () {
    $pic = createSmsNotificationUser('pic');
    $categoryId = createSmsNotificationCategory();
    $request = MaintenanceRequest::query()->findOrFail(createSmsNotificationRequest($pic, $categoryId));
    $templates = app(SmsMessageTemplates::class);

    foreach ([
        'request_submitted',
        'request_emergency',
        'request_scheduled',
        'request_in_progress',
        'request_completed',
        'request_confirmed',
    ] as $eventType) {
        $message = $templates->messageFor($eventType, $request);

        expect($message)
            ->toContain($request->request_number)
            ->toContain('BPSU Maintenance')
            ->not->toBe('');
    }
});

test('request workflow events create sms logs with durable delivery metadata', function () {
    $pic = createSmsNotificationUser('pic', [
        'employee_id' => 'PIC-SMS-002',
        'username' => 'pic-sms-2',
        'contact_number' => '09171111111',
    ]);
    $gesu = createSmsNotificationUser('gesu', [
        'employee_id' => 'GESU-SMS-001',
        'username' => 'gesu-sms',
        'contact_number' => '09172222222',
    ]);
    $personnel = createSmsNotificationUser('personnel', [
        'employee_id' => 'PERSONNEL-SMS-001',
        'username' => 'personnel-sms',
        'contact_number' => '09173333333',
    ]);
    $categoryId = createSmsNotificationCategory();

    $picToken = $pic->createToken('test-device')->plainTextToken;
    $submitResponse = $this->withToken($picToken)
        ->postJson('/api/v1/requests', [
            'office_id' => $pic->office_id,
            'category_id' => $categoryId,
            'location_building' => 'CEA Building',
            'room_area' => 'Room 201',
            'description' => 'Light fixture is flickering.',
            'urgency_level' => 'emergency',
            'preferred_schedule' => '2026-07-01 09:00:00',
            'contact_person' => 'Office PIC',
            'contact_number' => '09170000001',
        ])
        ->assertCreated();

    $requestId = $submitResponse->json('data.id');

    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $gesu->contact_number,
        'event_type' => 'request_submitted',
        'sending_status' => 'logged',
    ]);
    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $gesu->contact_number,
        'event_type' => 'request_emergency',
        'sending_status' => 'logged',
    ]);

    DB::table('maintenance_requests')->where('id', $requestId)->update([
        'current_status' => 'assessed',
        'priority_level' => 'emergency',
        'assessment_remarks' => 'Emergency repair.',
    ]);

    $gesuToken = $gesu->createToken('test-device')->plainTextToken;
    auth()->forgetGuards();
    $this->flushHeaders()
        ->withToken($gesuToken)
        ->patchJson("/api/v1/gesu/requests/{$requestId}/schedule", [
            'assigned_to_user_id' => $personnel->id,
            'scheduled_at' => '2026-06-28 09:30:00',
        ])
        ->assertOk();

    foreach ([$personnel->contact_number, $pic->contact_number] as $recipientNumber) {
        $this->assertDatabaseHas('sms_logs', [
            'request_id' => $requestId,
            'recipient_number' => $recipientNumber,
            'event_type' => 'request_scheduled',
            'sending_status' => 'logged',
        ]);
    }

    $personnelToken = $personnel->createToken('test-device')->plainTextToken;
    auth()->forgetGuards();
    $this->flushHeaders()
        ->withToken($personnelToken)
        ->patchJson("/api/v1/personnel/tasks/{$requestId}/start")
        ->assertOk();
    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $pic->contact_number,
        'event_type' => 'request_in_progress',
        'sending_status' => 'logged',
    ]);

    DB::table('work_updates')->insert([
        'request_id' => $requestId,
        'personnel_user_id' => $personnel->id,
        'action_taken' => 'Replaced light fixture.',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    auth()->forgetGuards();
    $this->flushHeaders()
        ->withToken($personnelToken)
        ->patchJson("/api/v1/personnel/tasks/{$requestId}/complete")
        ->assertOk();
    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $pic->contact_number,
        'event_type' => 'request_completed',
        'sending_status' => 'logged',
    ]);

    auth()->forgetGuards();
    $this->flushHeaders()
        ->withToken($picToken)
        ->postJson("/api/v1/pic/requests/{$requestId}/confirm", [
            'rating' => 5,
        ])
        ->assertOk();
    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $personnel->contact_number,
        'event_type' => 'request_confirmed',
        'sending_status' => 'logged',
    ]);

    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'event_type' => 'request_confirmed',
    ]);
    expect(DB::table('sms_logs')->where('request_id', $requestId)->whereNull('created_at')->count())->toBe(0);
});

test('sms gateway failure records failed log without rolling back request workflow', function () {
    app()->bind(SmsGateway::class, fn () => new class implements SmsGateway {
        public function send(string $recipientNumber, string $message): void
        {
            throw new RuntimeException('Provider unavailable.');
        }
    });

    $pic = createSmsNotificationUser('pic');
    $gesu = createSmsNotificationUser('gesu', [
        'employee_id' => 'GESU-SMS-FAIL',
        'username' => 'gesu-sms-fail',
        'contact_number' => '09179999999',
    ]);
    $categoryId = createSmsNotificationCategory();
    $token = $pic->createToken('test-device')->plainTextToken;

    $response = $this->withToken($token)
        ->postJson('/api/v1/requests', [
            'office_id' => $pic->office_id,
            'category_id' => $categoryId,
            'location_building' => 'CEA Building',
            'room_area' => 'Room 201',
            'description' => 'Light fixture is flickering.',
            'urgency_level' => 'normal',
            'contact_person' => 'Office PIC',
            'contact_number' => '09170000001',
        ])
        ->assertCreated();

    $requestId = $response->json('data.id');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'current_status' => 'submitted',
    ]);
    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $gesu->contact_number,
        'event_type' => 'request_submitted',
        'sending_status' => 'failed',
    ]);
});
