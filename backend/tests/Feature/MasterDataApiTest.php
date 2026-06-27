<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createMasterDataUser(string $roleName, array $attributes = []): User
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
        'employee_id' => strtoupper($roleName).'-MASTER-001',
        'username' => $roleName.'-master',
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

test('authenticated users can list active offices and categories', function () {
    $user = createMasterDataUser('pic');

    DB::table('categories')->insert([
        ['name' => 'Electrical', 'description' => null, 'status' => 'active', 'created_at' => now(), 'updated_at' => now()],
        ['name' => 'Archived Category', 'description' => null, 'status' => 'inactive', 'created_at' => now(), 'updated_at' => now()],
    ]);

    $token = $user->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->getJson('/api/v1/offices')
        ->assertOk()
        ->assertJsonPath('data.0.name', 'Pic Office')
        ->assertJsonMissingPath('data.0.contact_person')
        ->assertJsonMissingPath('data.0.contact_number');

    $this->withToken($token)
        ->getJson('/api/v1/categories')
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.name', 'Electrical');
});

test('admin can create and update offices categories and users', function () {
    $admin = createMasterDataUser('admin');
    $picRoleId = DB::table('roles')->insertGetId([
        'name' => 'pic',
        'description' => 'PIC role',
        'created_at' => now(),
        'updated_at' => now(),
    ]);
    $token = $admin->createToken('test-device')->plainTextToken;

    $officeId = $this->withToken($token)
        ->postJson('/api/v1/admin/offices', [
            'name' => 'Registrar Office',
            'building' => 'Administration Building',
            'contact_person' => 'Registrar PIC',
            'contact_number' => '09170000001',
        ])
        ->assertCreated()
        ->assertJsonPath('data.name', 'Registrar Office')
        ->json('data.id');

    $this->withToken($token)
        ->patchJson("/api/v1/admin/offices/{$officeId}", [
            'status' => 'inactive',
        ])
        ->assertOk()
        ->assertJsonPath('data.status', 'inactive');

    $categoryId = $this->withToken($token)
        ->postJson('/api/v1/admin/categories', [
            'name' => 'Network Cabling',
            'description' => 'Structured cabling concerns',
        ])
        ->assertCreated()
        ->assertJsonPath('data.name', 'Network Cabling')
        ->json('data.id');

    $this->withToken($token)
        ->patchJson("/api/v1/admin/categories/{$categoryId}", [
            'status' => 'inactive',
        ])
        ->assertOk()
        ->assertJsonPath('data.status', 'inactive');

    $userId = $this->withToken($token)
        ->postJson('/api/v1/admin/users', [
            'name' => 'Registrar PIC',
            'email' => 'registrar-pic@example.test',
            'employee_id' => 'BPSU-REG-001',
            'username' => 'registrar-pic',
            'password' => 'password',
            'role_id' => $picRoleId,
            'office_id' => $officeId,
            'contact_number' => '09170000002',
        ])
        ->assertCreated()
        ->assertJsonPath('data.username', 'registrar-pic')
        ->assertJsonPath('data.role', 'pic')
        ->json('data.id');

    $this->withToken($token)
        ->patchJson("/api/v1/admin/users/{$userId}", [
            'status' => 'inactive',
        ])
        ->assertOk()
        ->assertJsonPath('data.status', 'inactive');
});

test('non admin users cannot write master data', function () {
    $pic = createMasterDataUser('pic');
    $token = $pic->createToken('test-device')->plainTextToken;

    $this->withToken($token)
        ->postJson('/api/v1/admin/categories', [
            'name' => 'Unauthorized Category',
        ])
        ->assertForbidden();
});
