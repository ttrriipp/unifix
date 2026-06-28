<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createSchedulingUser(string $roleName, array $attributes = []): User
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
        'name' => ucfirst($roleName).' Scheduling Office '.($attributes['username'] ?? uniqid()),
        'building' => 'Main Campus',
        'contact_person' => ucfirst($roleName).' Contact',
        'contact_number' => '09000000000',
        'status' => 'active',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    return User::factory()->create([
        'employee_id' => strtoupper($roleName).'-SCHEDULE-001',
        'username' => $roleName.'-schedule',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

function createSchedulingRequest(
    User $pic,
    int $categoryId,
    string $status = 'assessed',
    string $requestNumber = 'MR-2026-SCHED-001',
): int {
    return DB::table('maintenance_requests')->insertGetId([
        'request_number' => $requestNumber,
        'office_id' => $pic->office_id,
        'requested_by_user_id' => $pic->id,
        'category_id' => $categoryId,
        'location_building' => 'Administration Building',
        'room_area' => 'Lobby',
        'description' => 'Door hinge needs replacement.',
        'urgency_level' => 'normal',
        'priority_level' => 'high',
        'current_status' => $status,
        'contact_person' => 'Office PIC',
        'contact_number' => '09170000001',
        'assessment_remarks' => 'Ready for maintenance assignment.',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
}

test('gesu can schedule assessed requests and assign active personnel', function () {
    $gesu = createSchedulingUser('gesu');
    $pic = createSchedulingUser('pic');
    $personnel = createSchedulingUser('personnel', [
        'employee_id' => 'PERSONNEL-SCHEDULE-002',
        'username' => 'personnel-schedule-2',
        'contact_number' => '09172223333',
    ]);

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Building / Classroom / Structural',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    $requestId = createSchedulingRequest($pic, $categoryId);
    $token = $gesu->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/gesu/requests/{$requestId}/schedule", [
            'assigned_to_user_id' => $personnel->id,
            'scheduled_at' => '2026-06-28 09:30:00',
            'schedule_remarks' => 'Assign for morning repair.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'scheduled')
        ->assertJsonPath('data.assigned_to_id', $personnel->id)
        ->assertJsonPath('data.assigned_to_name', $personnel->name)
        ->assertJsonPath('data.scheduled_at', '2026-06-28T09:30:00.000000Z');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'current_status' => 'scheduled',
        'assigned_to_user_id' => $personnel->id,
    ]);

    $this->assertDatabaseHas('request_status_logs', [
        'request_id' => $requestId,
        'old_status' => 'assessed',
        'new_status' => 'scheduled',
        'remarks' => 'Assign for morning repair.',
        'updated_by_user_id' => $gesu->id,
    ]);

    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => '09172223333',
        'event_type' => 'request_scheduled',
        'sending_status' => 'logged',
    ]);

    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => $pic->contact_number,
        'event_type' => 'request_scheduled',
        'sending_status' => 'logged',
    ]);
});

test('gesu can list active personnel for scheduling', function () {
    $gesu = createSchedulingUser('gesu');
    createSchedulingUser('personnel', [
        'employee_id' => 'PERSONNEL-SCHEDULE-003',
        'username' => 'personnel-schedule-3',
        'name' => 'Active Personnel',
        'contact_number' => '09175556666',
    ]);
    createSchedulingUser('personnel', [
        'employee_id' => 'PERSONNEL-SCHEDULE-INACTIVE',
        'username' => 'personnel-schedule-inactive',
        'name' => 'Inactive Personnel',
        'status' => 'inactive',
    ]);

    $token = $gesu->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/gesu/personnel')
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.name', 'Active Personnel')
        ->assertJsonPath('data.0.contact_number', '09175556666');
});

test('non gesu users cannot list personnel for scheduling', function () {
    $pic = createSchedulingUser('pic');
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/gesu/personnel')
        ->assertForbidden();
});

test('personnel can query only their assigned scheduled tasks', function () {
    $pic = createSchedulingUser('pic');
    $personnel = createSchedulingUser('personnel');
    $otherPersonnel = createSchedulingUser('personnel', [
        'employee_id' => 'PERSONNEL-SCHEDULE-OTHER',
        'username' => 'personnel-schedule-other',
    ]);

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Electrical',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    $assignedRequestId = createSchedulingRequest($pic, $categoryId, 'scheduled', 'MR-2026-SCHED-002');
    $otherRequestId = createSchedulingRequest($pic, $categoryId, 'scheduled', 'MR-2026-SCHED-003');

    DB::table('maintenance_requests')->where('id', $assignedRequestId)->update([
        'assigned_to_user_id' => $personnel->id,
        'scheduled_at' => '2026-06-28 09:30:00',
    ]);
    DB::table('maintenance_requests')->where('id', $otherRequestId)->update([
        'assigned_to_user_id' => $otherPersonnel->id,
        'scheduled_at' => '2026-06-28 10:30:00',
    ]);

    $token = $personnel->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/personnel/tasks')
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.request_number', 'MR-2026-SCHED-002');
});

test('non gesu users cannot schedule requests', function () {
    $pic = createSchedulingUser('pic');

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Plumbing',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    $requestId = createSchedulingRequest($pic, $categoryId);
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/gesu/requests/{$requestId}/schedule", [
            'assigned_to_user_id' => $pic->id,
            'scheduled_at' => '2026-06-28 09:30:00',
        ])
        ->assertForbidden();
});
