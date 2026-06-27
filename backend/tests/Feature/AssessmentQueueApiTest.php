<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createAssessmentQueueUser(string $roleName, array $attributes = []): User
{
    $now = now();

    $roleId = DB::table('roles')->insertGetId([
        'name' => $roleName,
        'description' => ucfirst($roleName).' role',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    $officeId = DB::table('offices')->insertGetId([
        'name' => ucfirst($roleName).' Office',
        'building' => 'Main Campus',
        'contact_person' => ucfirst($roleName).' Contact',
        'contact_number' => '09000000000',
        'status' => 'active',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    return User::factory()->create([
        'employee_id' => strtoupper($roleName).'-QUEUE-001',
        'username' => $roleName.'-queue',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

function createAssessmentQueueRequest(
    User $pic,
    int $categoryId,
    string $requestNumber,
    string $priority,
    string $createdAt,
    string $status = 'submitted',
): int {
    return DB::table('maintenance_requests')->insertGetId([
        'request_number' => $requestNumber,
        'office_id' => $pic->office_id,
        'requested_by_user_id' => $pic->id,
        'category_id' => $categoryId,
        'location_building' => 'CEA Building',
        'room_area' => 'Room 201',
        'description' => "Concern {$requestNumber}",
        'urgency_level' => 'normal',
        'priority_level' => $priority,
        'current_status' => $status,
        'contact_person' => 'Office PIC',
        'contact_number' => '09170000001',
        'created_at' => $createdAt,
        'updated_at' => $createdAt,
    ]);
}

test('gesu can view queue ordered by priority then submission time', function () {
    $gesu = createAssessmentQueueUser('gesu');
    $pic = createAssessmentQueueUser('pic');

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Electrical',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    createAssessmentQueueRequest($pic, $categoryId, 'MR-2026-0001', 'normal', '2026-06-27 08:00:00');
    createAssessmentQueueRequest($pic, $categoryId, 'MR-2026-0002', 'emergency', '2026-06-27 09:00:00');
    createAssessmentQueueRequest($pic, $categoryId, 'MR-2026-0003', 'high', '2026-06-27 07:00:00');
    createAssessmentQueueRequest($pic, $categoryId, 'MR-2026-0004', 'emergency', '2026-06-27 06:00:00');

    $token = $gesu->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/gesu/requests/queue')
        ->assertOk()
        ->assertJsonPath('data.0.request_number', 'MR-2026-0004')
        ->assertJsonPath('data.1.request_number', 'MR-2026-0002')
        ->assertJsonPath('data.2.request_number', 'MR-2026-0003')
        ->assertJsonPath('data.3.request_number', 'MR-2026-0001');
});

test('gesu can receive submitted requests and create a status log', function () {
    $gesu = createAssessmentQueueUser('gesu');
    $pic = createAssessmentQueueUser('pic');

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Electrical',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    $requestId = createAssessmentQueueRequest($pic, $categoryId, 'MR-2026-0005', 'normal', '2026-06-27 08:00:00');
    $token = $gesu->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/gesu/requests/{$requestId}/receive", [
            'remarks' => 'Request acknowledged by GESU.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'received');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'current_status' => 'received',
    ]);

    $this->assertDatabaseHas('request_status_logs', [
        'request_id' => $requestId,
        'old_status' => 'submitted',
        'new_status' => 'received',
        'remarks' => 'Request acknowledged by GESU.',
        'updated_by_user_id' => $gesu->id,
    ]);
});

test('gesu can assess requests with priority and remarks', function () {
    $gesu = createAssessmentQueueUser('gesu');
    $pic = createAssessmentQueueUser('pic');

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Electrical',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    $requestId = createAssessmentQueueRequest($pic, $categoryId, 'MR-2026-0006', 'normal', '2026-06-27 08:00:00', 'received');
    $token = $gesu->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/gesu/requests/{$requestId}/assessment", [
            'priority_level' => 'emergency',
            'assessment_remarks' => 'Safety risk near the electrical panel.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'assessed')
        ->assertJsonPath('data.priority_level', 'emergency');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'priority_level' => 'emergency',
        'current_status' => 'assessed',
        'assessment_remarks' => 'Safety risk near the electrical panel.',
    ]);

    $this->assertDatabaseHas('request_status_logs', [
        'request_id' => $requestId,
        'old_status' => 'received',
        'new_status' => 'assessed',
        'updated_by_user_id' => $gesu->id,
    ]);
});

test('non gesu users cannot access assessment actions', function () {
    $pic = createAssessmentQueueUser('pic');
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/gesu/requests/queue')
        ->assertForbidden();
});
