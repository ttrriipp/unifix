<?php

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;

uses(RefreshDatabase::class);

test('a sanctum bearer token can access the authenticated user endpoint', function () {
    $user = User::factory()->create([
        'name' => 'BPSU PIC User',
        'email' => 'pic@example.test',
    ]);

    $token = $user->createToken('android-app')->plainTextToken;

    $response = $this->withToken($token)->getJson('/api/v1/me');

    $response
        ->assertOk()
        ->assertJsonPath('data.id', $user->id)
        ->assertJsonPath('data.name', 'BPSU PIC User')
        ->assertJsonPath('data.email', 'pic@example.test');

    $this->assertDatabaseHas('personal_access_tokens', [
        'tokenable_id' => $user->id,
        'tokenable_type' => User::class,
        'name' => 'android-app',
    ]);
});

test('the authenticated user endpoint rejects unauthenticated requests', function () {
    $this->getJson('/api/v1/me')->assertUnauthorized();
});
