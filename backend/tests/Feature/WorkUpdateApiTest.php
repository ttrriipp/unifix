<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createWorkUpdateUser(string $roleName, array $attributes = []): User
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
        'name' => ucfirst($roleName).' Work Office '.($attributes['username'] ?? uniqid()),
        'building' => 'Main Campus',
        'contact_person' => ucfirst($roleName).' Contact',
        'contact_number' => '09000000000',
        'status' => 'active',
        'created_at' => $now,
        'updated_at' => $now,
    ]);

    return User::factory()->create([
        'employee_id' => strtoupper($roleName).'-WORK-001',
        'username' => $roleName.'-work',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

function createWorkUpdateCategory(): int
{
    return DB::table('categories')->insertGetId([
        'name' => 'Building / Classroom / Structural',
        'description' => null,
        'status' => 'active',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
}

function createAssignedWorkRequest(
    User $pic,
    User $personnel,
    int $categoryId,
    string $status = 'scheduled',
    string $requestNumber = 'MR-2026-WORK-001',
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
        'assessment_remarks' => 'Ready for maintenance work.',
        'assigned_to_user_id' => $personnel->id,
        'scheduled_at' => '2026-06-28 09:30:00',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
}

test('assigned personnel can start scheduled work', function () {
    $pic = createWorkUpdateUser('pic');
    $personnel = createWorkUpdateUser('personnel');
    $requestId = createAssignedWorkRequest($pic, $personnel, createWorkUpdateCategory());
    $token = $personnel->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/personnel/tasks/{$requestId}/start", [
            'remarks' => 'Started inspection.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'in_progress');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'current_status' => 'in_progress',
    ]);

    $this->assertDatabaseHas('request_status_logs', [
        'request_id' => $requestId,
        'old_status' => 'scheduled',
        'new_status' => 'in_progress',
        'updated_by_user_id' => $personnel->id,
    ]);
});

test('assigned personnel can record action and materials used', function () {
    $pic = createWorkUpdateUser('pic');
    $personnel = createWorkUpdateUser('personnel');
    $requestId = createAssignedWorkRequest($pic, $personnel, createWorkUpdateCategory(), 'in_progress');
    $token = $personnel->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson("/api/v1/personnel/tasks/{$requestId}/work-updates", [
            'action_taken' => 'Replaced damaged hinge.',
            'remarks' => 'Door now closes properly.',
            'materials' => [
                [
                    'material_name' => 'Door hinge',
                    'quantity' => 2,
                    'unit' => 'pcs',
                    'remarks' => 'Heavy duty',
                ],
            ],
        ])
        ->assertCreated()
        ->assertJsonPath('data.action_taken', 'Replaced damaged hinge.');

    $this->assertDatabaseHas('work_updates', [
        'request_id' => $requestId,
        'personnel_user_id' => $personnel->id,
        'action_taken' => 'Replaced damaged hinge.',
    ]);

    $this->assertDatabaseHas('materials_used', [
        'request_id' => $requestId,
        'material_name' => 'Door hinge',
        'quantity' => 2,
        'unit' => 'pcs',
    ]);
});

test('assigned personnel can complete only after action details exist', function () {
    $pic = createWorkUpdateUser('pic');
    $personnel = createWorkUpdateUser('personnel');
    $requestId = createAssignedWorkRequest($pic, $personnel, createWorkUpdateCategory(), 'in_progress');
    $token = $personnel->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/personnel/tasks/{$requestId}/complete")
        ->assertStatus(422);

    DB::table('work_updates')->insert([
        'request_id' => $requestId,
        'personnel_user_id' => $personnel->id,
        'action_taken' => 'Replaced damaged hinge.',
        'remarks' => 'Door now closes properly.',
        'created_at' => now(),
        'updated_at' => now(),
    ]);

    $this->withToken($token)
        ->patchJson("/api/v1/personnel/tasks/{$requestId}/complete", [
            'remarks' => 'Ready for requester confirmation.',
        ])
        ->assertOk()
        ->assertJsonPath('data.current_status', 'completed');

    $this->assertDatabaseHas('maintenance_requests', [
        'id' => $requestId,
        'current_status' => 'completed',
    ]);
});

test('personnel cannot update tasks assigned to someone else', function () {
    $pic = createWorkUpdateUser('pic');
    $personnel = createWorkUpdateUser('personnel');
    $otherPersonnel = createWorkUpdateUser('personnel', [
        'employee_id' => 'PERSONNEL-WORK-OTHER',
        'username' => 'personnel-work-other',
    ]);
    $requestId = createAssignedWorkRequest($pic, $otherPersonnel, createWorkUpdateCategory());
    $token = $personnel->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->patchJson("/api/v1/personnel/tasks/{$requestId}/start")
        ->assertNotFound();
});
