<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createFeedbackReportsUser(string $roleName, array $attributes = []): User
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
        'name' => ucfirst($roleName).' Reports Office '.($attributes['username'] ?? uniqid()),
        'building' => 'Main Campus',
        'contact_person' => ucfirst($roleName).' Contact',
        'contact_number' => '09000000000',
        'status' => 'active',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    return User::factory()->create([
        'employee_id' => strtoupper($roleName).'-REPORT-001',
        'username' => $roleName.'-report',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

function createFeedbackReportsCategory(string $name = 'Electrical'): int
{
    return DB::table('categories')->insertGetId([
        'name' => $name,
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
}

function createFeedbackReportsRequest(
    User $pic,
    User $personnel,
    int $categoryId,
    array $attributes = [],
): int {
    return DB::table('maintenance_requests')->insertGetId([
        'request_number' => $attributes['request_number'] ?? 'MR-2026-REPORT-001',
        'office_id' => $attributes['office_id'] ?? $pic->office_id,
        'requested_by_user_id' => $pic->id,
        'category_id' => $categoryId,
        'location_building' => 'CEA Building',
        'room_area' => 'Room 201',
        'description' => 'Light fixture is flickering.',
        'urgency_level' => 'normal',
        'priority_level' => $attributes['priority_level'] ?? 'high',
        'current_status' => $attributes['current_status'] ?? 'completed',
        'contact_person' => 'Office PIC',
        'contact_number' => '09170000001',
        'assessment_remarks' => 'Ready for maintenance work.',
        'assigned_to_user_id' => $personnel->id,
        'scheduled_at' => '2026-06-28 09:30:00',
        'completion_date' => $attributes['completion_date'] ?? '2026-06-28 11:00:00',
        'created_at' => $attributes['created_at'] ?? '2026-06-28 08:00:00',
        'updated_at' => $attributes['updated_at'] ?? '2026-06-28 11:00:00',
    ]);
}

test('pic can confirm completed request and save feedback', function () {
    $pic = createFeedbackReportsUser('pic');
    $personnel = createFeedbackReportsUser('personnel');
    $requestId = createFeedbackReportsRequest($pic, $personnel, createFeedbackReportsCategory());
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson("/api/v1/pic/requests/{$requestId}/confirm", [
            'rating' => 5,
            'remarks' => 'Resolved quickly.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'confirmed')
        ->assertJsonPath('data.feedback.rating', 5);

    $this->assertDatabaseHas('feedback', [
        'request_id' => $requestId,
        'confirmed_by_user_id' => $pic->id,
        'is_satisfactory' => true,
        'rating' => 5,
        'remarks' => 'Resolved quickly.',
    ]);

    $this->assertDatabaseHas('request_status_logs', [
        'request_id' => $requestId,
        'old_status' => 'completed',
        'new_status' => 'confirmed',
        'updated_by_user_id' => $pic->id,
    ]);
});

test('pic can reopen unsatisfactory completed request with feedback', function () {
    $pic = createFeedbackReportsUser('pic');
    $personnel = createFeedbackReportsUser('personnel');
    $requestId = createFeedbackReportsRequest($pic, $personnel, createFeedbackReportsCategory());
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson("/api/v1/pic/requests/{$requestId}/reopen", [
            'rating' => 2,
            'remarks' => 'The light still flickers.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'reopened')
        ->assertJsonPath('data.feedback.is_satisfactory', false);

    $this->assertDatabaseHas('feedback', [
        'request_id' => $requestId,
        'confirmed_by_user_id' => $pic->id,
        'is_satisfactory' => false,
        'rating' => 2,
        'remarks' => 'The light still flickers.',
    ]);
});

test('pic cannot confirm request from another office user', function () {
    $pic = createFeedbackReportsUser('pic');
    $otherPic = createFeedbackReportsUser('pic', [
        'employee_id' => 'PIC-REPORT-OTHER',
        'username' => 'pic-report-other',
    ]);
    $personnel = createFeedbackReportsUser('personnel');
    $requestId = createFeedbackReportsRequest($otherPic, $personnel, createFeedbackReportsCategory());
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson("/api/v1/pic/requests/{$requestId}/confirm", [
            'rating' => 4,
        ])
        ->assertNotFound();
});

test('gesu and admin can filter request reports', function () {
    $pic = createFeedbackReportsUser('pic');
    $gesu = createFeedbackReportsUser('gesu');
    $admin = createFeedbackReportsUser('admin');
    $personnel = createFeedbackReportsUser('personnel');
    $categoryId = createFeedbackReportsCategory('Electrical');
    $otherCategoryId = createFeedbackReportsCategory('Plumbing');
    $matchingRequestId = createFeedbackReportsRequest($pic, $personnel, $categoryId, [
        'request_number' => 'MR-2026-REPORT-010',
        'priority_level' => 'emergency',
        'current_status' => 'confirmed',
        'created_at' => '2026-06-10 08:00:00',
        'updated_at' => '2026-06-10 12:00:00',
    ]);
    createFeedbackReportsRequest($pic, $personnel, $otherCategoryId, [
        'request_number' => 'MR-2026-REPORT-011',
        'priority_level' => 'low',
        'current_status' => 'completed',
        'created_at' => '2026-05-10 08:00:00',
        'updated_at' => '2026-05-10 12:00:00',
    ]);

    DB::table('work_updates')->insert([
        'request_id' => $matchingRequestId,
        'personnel_user_id' => $personnel->id,
        'action_taken' => 'Replaced light fixture.',
        'remarks' => 'Installed replacement.',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    DB::table('materials_used')->insert([
        'request_id' => $matchingRequestId,
        'material_name' => 'LED tube',
        'quantity' => 1,
        'unit' => 'pc',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    DB::table('feedback')->insert([
        'request_id' => $matchingRequestId,
        'confirmed_by_user_id' => $pic->id,
        'is_satisfactory' => true,
        'rating' => 5,
        'remarks' => 'Working well.',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    $gesuToken = $gesu->createToken('test-device')->plainTextToken;
    $adminToken = $admin->createToken('test-device')->plainTextToken;

    $this->withToken($gesuToken)
        ->getJson("/api/v1/reports/requests?date_from=2026-06-01&date_to=2026-06-30&office_id={$pic->office_id}&category_id={$categoryId}&status=confirmed&priority=emergency&personnel_id={$personnel->id}")
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.request_number', 'MR-2026-REPORT-010')
        ->assertJsonPath('data.0.action_taken', 'Replaced light fixture.')
        ->assertJsonPath('data.0.materials.0.material_name', 'LED tube')
        ->assertJsonPath('data.0.feedback.rating', 5);

    $this->withToken($adminToken)
        ->getJson('/api/v1/reports/requests?status=confirmed')
        ->assertOk()
        ->assertJsonPath('data.0.id', $matchingRequestId);
});

test('pic cannot access request reports', function () {
    $pic = createFeedbackReportsUser('pic');
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/reports/requests')
        ->assertForbidden();
});
