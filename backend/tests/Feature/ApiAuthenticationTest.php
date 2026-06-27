<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

uses(RefreshDatabase::class);

function createApiTestUser(string $roleName, array $attributes = []): User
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
        'employee_id' => strtoupper($roleName).'-001',
        'username' => $roleName,
        'role_id' => $roleId,
        'office_id' => $officeId,
        'contact_number' => '09170000000',
        'status' => 'active',
        'password' => Hash::make('password'),
        ...$attributes,
    ]);
}

test('active users can log in with a username and receive an api token', function () {
    createApiTestUser('pic', [
        'name' => 'Office PIC',
        'email' => 'pic-login@example.test',
    ]);

    $response = $this->postJson('/api/v1/auth/login', [
        'login' => 'pic',
        'password' => 'password',
        'device_name' => 'android-test',
    ]);

    $response
        ->assertOk()
        ->assertJsonStructure(['data' => ['token', 'user' => ['id', 'name', 'email', 'username', 'role']]])
        ->assertJsonPath('data.user.username', 'pic')
        ->assertJsonPath('data.user.role', 'pic');

    expect(User::query()->where('username', 'pic')->first()->tokens()->count())->toBe(1);
});

test('inactive users cannot log in', function () {
    createApiTestUser('pic', [
        'username' => 'inactive-pic',
        'employee_id' => 'PIC-INACTIVE-001',
        'email' => 'inactive-pic@example.test',
        'status' => 'inactive',
    ]);

    $this->postJson('/api/v1/auth/login', [
        'login' => 'inactive-pic',
        'password' => 'password',
        'device_name' => 'android-test',
    ])->assertUnprocessable();
});

test('logout revokes the current api token', function () {
    createApiTestUser('gesu', [
        'email' => 'gesu-login@example.test',
    ]);

    $loginResponse = $this->postJson('/api/v1/auth/login', [
        'login' => 'gesu',
        'password' => 'password',
        'device_name' => 'android-test',
    ]);

    $token = $loginResponse->json('data.token');

    $this->withToken($token)->postJson('/api/v1/auth/logout')->assertNoContent();

    expect(User::query()->where('username', 'gesu')->first()->tokens()->count())->toBe(0);
});

test('role middleware allows users with the required role', function () {
    createApiTestUser('admin', [
        'email' => 'admin-role@example.test',
    ]);

    $adminLoginResponse = $this->postJson('/api/v1/auth/login', [
        'login' => 'admin',
        'password' => 'password',
        'device_name' => 'android-test',
    ])->assertJsonPath('data.user.role', 'admin');

    $adminToken = $adminLoginResponse->json('data.token');

    $this->withToken($adminToken)->getJson('/api/v1/admin/health')->assertOk();
});

test('role middleware rejects users without the required role', function () {
    createApiTestUser('pic', [
        'email' => 'pic-role@example.test',
    ]);

    $picLoginResponse = $this->postJson('/api/v1/auth/login', [
        'login' => 'pic',
        'password' => 'password',
        'device_name' => 'android-test',
    ])->assertJsonPath('data.user.role', 'pic');

    $picToken = $picLoginResponse->json('data.token');

    $this->withToken($picToken)->getJson('/api/v1/admin/health')->assertForbidden();
});
