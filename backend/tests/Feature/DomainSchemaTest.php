<?php

use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

uses(RefreshDatabase::class);

test('the maintenance domain tables expose the MVP schema', function () {
    expect(Schema::hasColumns('users', [
        'name',
        'email',
        'employee_id',
        'username',
        'role_id',
        'office_id',
        'contact_number',
        'status',
    ]))->toBeTrue();

    expect(Schema::hasColumns('roles', ['name', 'description']))->toBeTrue();
    expect(Schema::hasColumns('offices', ['name', 'building', 'contact_person', 'contact_number', 'status']))->toBeTrue();
    expect(Schema::hasColumns('categories', ['name', 'description', 'status']))->toBeTrue();

    expect(Schema::hasColumns('maintenance_requests', [
        'request_number',
        'office_id',
        'requested_by_user_id',
        'category_id',
        'location_building',
        'room_area',
        'description',
        'urgency_level',
        'priority_level',
        'current_status',
        'photo_path',
        'preferred_schedule',
        'contact_person',
        'contact_number',
        'additional_remarks',
        'assessment_remarks',
        'assigned_to_user_id',
        'scheduled_at',
        'completion_date',
    ]))->toBeTrue();

    expect(Schema::hasColumns('request_status_logs', ['request_id', 'old_status', 'new_status', 'remarks', 'updated_by_user_id']))->toBeTrue();
    expect(Schema::hasColumns('work_updates', ['request_id', 'personnel_user_id', 'start_time', 'end_time', 'action_taken', 'remarks']))->toBeTrue();
    expect(Schema::hasColumns('materials_used', ['request_id', 'material_name', 'quantity', 'unit', 'remarks']))->toBeTrue();
    expect(Schema::hasColumns('sms_logs', ['request_id', 'recipient_number', 'message', 'event_type', 'sending_status']))->toBeTrue();
    expect(Schema::hasColumns('feedback', ['request_id', 'confirmed_by_user_id', 'is_satisfactory', 'rating', 'remarks']))->toBeTrue();
});

test('the database seeder creates MVP roles categories offices and sample accounts', function () {
    $this->seed();

    expect(DB::table('roles')->pluck('name')->all())->toEqualCanonicalizing([
        'admin',
        'gesu',
        'personnel',
        'pic',
    ]);

    expect(DB::table('categories')->count())->toBe(9);
    expect(DB::table('offices')->where('name', 'General Services Unit')->exists())->toBeTrue();

    foreach (['admin', 'gesu', 'personnel', 'pic'] as $username) {
        expect(DB::table('users')->where('username', $username)->where('status', 'active')->exists())->toBeTrue();
    }
});
