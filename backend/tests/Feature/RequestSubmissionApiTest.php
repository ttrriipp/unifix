<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createRequestSubmissionUser(string $roleName, array $attributes = []): User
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
        'name' => ucfirst($roleName).' Office '.($attributes['username'] ?? uniqid()),
        'building' => 'Main Campus',
        'contact_person' => ucfirst($roleName).' Contact',
        'contact_number' => '09000000000',
        'status' => 'active',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    return User::factory()->create([
        'employee_id' => strtoupper($roleName).'-REQUEST-001',
        'username' => $roleName.'-request',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

test('pic users can submit maintenance requests with status log and sms log', function () {
    $pic = createRequestSubmissionUser('pic');
    createRequestSubmissionUser('gesu', [
        'employee_id' => 'GESU-REQUEST-001',
        'username' => 'gesu-request',
        'email' => 'gesu-request@example.test',
        'contact_number' => '09170009999',
    ]);

    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Electrical',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    $token = $pic->createToken('test-device')->plainTextToken;

    $response = $this->withToken($token)
        ->postJson('/api/v1/requests', [
            'office_id' => $pic->office_id,
            'category_id' => $categoryId,
            'location_building' => 'CEA Building',
            'room_area' => 'Room 201',
            'description' => 'Light fixture is flickering.',
            'urgency_level' => 'normal',
            'preferred_schedule' => '2026-07-01 09:00:00',
            'contact_person' => 'Office PIC',
            'contact_number' => '09170000001',
            'photo_path' => 'requests/flickering-light.jpg',
            'additional_remarks' => 'Please inspect before afternoon classes.',
        ])
        ->assertCreated()
        ->assertJsonPath('data.request_number', 'MR-'.now()->format('Y').'-0001')
        ->assertJsonPath('data.current_status', 'submitted')
        ->assertJsonPath('data.contact_person', 'Office PIC');

    $requestId = $response->json('data.id');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'requested_by_user_id' => $pic->id,
        'office_id' => $pic->office_id,
        'category_id' => $categoryId,
        'current_status' => 'submitted',
        'contact_person' => 'Office PIC',
        'contact_number' => '09170000001',
    ]);

    $this->assertDatabaseHas('request_status_logs', [
        'request_id' => $requestId,
        'old_status' => null,
        'new_status' => 'submitted',
        'updated_by_user_id' => $pic->id,
    ]);

    $this->assertDatabaseHas('sms_logs', [
        'request_id' => $requestId,
        'recipient_number' => '09170009999',
        'event_type' => 'request_submitted',
        'sending_status' => 'logged',
    ]);
});

test('non pic users cannot submit maintenance requests', function () {
    $gesu = createRequestSubmissionUser('gesu');
    $token = $gesu->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson('/api/v1/requests', [])
        ->assertForbidden();
});

test('pic users can list their own maintenance requests for tracking and feedback', function () {
    $pic = createRequestSubmissionUser('pic');
    $otherPic = createRequestSubmissionUser('pic', [
        'employee_id' => 'PIC-REQUEST-OTHER',
        'username' => 'pic-request-other',
        'email' => 'pic-request-other@example.test',
    ]);
    $categoryId = DB::table('categories')->insertGetId([
        'name' => 'Electrical',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    DB::table('maintenance_requests')->insert([
        [
            'request_number' => 'MR-2026-PIC-001',
            'office_id' => $pic->office_id,
            'requested_by_user_id' => $pic->id,
            'category_id' => $categoryId,
            'location_building' => 'CEA Building',
            'room_area' => 'Room 201',
            'description' => 'Light fixture is flickering.',
            'urgency_level' => 'normal',
            'priority_level' => 'high',
            'current_status' => 'completed',
            'contact_person' => 'Office PIC',
            'contact_number' => '09170000001',
            'completion_date' => '2026-06-28 11:00:00',
            'created_at' => '2026-06-28 08:00:00',
            'updated_at' => '2026-06-28 11:00:00',
        ],
        [
            'request_number' => 'MR-2026-PIC-002',
            'office_id' => $otherPic->office_id,
            'requested_by_user_id' => $otherPic->id,
            'category_id' => $categoryId,
            'location_building' => 'Main Building',
            'room_area' => 'Lobby',
            'description' => 'Unrelated request.',
            'urgency_level' => 'low',
            'priority_level' => null,
            'current_status' => 'submitted',
            'contact_person' => 'Other PIC',
            'contact_number' => '09170000002',
            'completion_date' => null,
            'created_at' => '2026-06-28 09:00:00',
            'updated_at' => '2026-06-28 09:00:00',
        ],
    ]);
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/requests')
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.request_number', 'MR-2026-PIC-001')
        ->assertJsonPath('data.0.current_status', 'completed')
        ->assertJsonPath('data.0.completion_date', '2026-06-28T11:00:00.000000Z');
});

test('request submission validates required fields', function () {
    $pic = createRequestSubmissionUser('pic');
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson('/api/v1/requests', [])
        ->assertUnprocessable()
        ->assertJsonValidationErrors([
            'office_id',
            'category_id',
            'location_building',
            'room_area',
            'description',
            'urgency_level',
            'contact_person',
            'contact_number',
        ]);
});
