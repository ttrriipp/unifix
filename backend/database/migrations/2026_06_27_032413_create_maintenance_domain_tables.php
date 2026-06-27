<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::create('roles', function (Blueprint $table): void {
            $table->id();
            $table->string('name')->unique();
            $table->string('description')->nullable();
            $table->timestamps();
        });

        Schema::create('offices', function (Blueprint $table): void {
            $table->id();
            $table->string('name')->unique();
            $table->string('building')->nullable();
            $table->string('contact_person')->nullable();
            $table->string('contact_number')->nullable();
            $table->string('status')->default('active');
            $table->timestamps();
        });

        Schema::create('categories', function (Blueprint $table): void {
            $table->id();
            $table->string('name')->unique();
            $table->string('description')->nullable();
            $table->string('status')->default('active');
            $table->timestamps();
        });

        Schema::table('users', function (Blueprint $table): void {
            $table->string('employee_id')->nullable()->unique()->after('id');
            $table->string('username')->nullable()->unique()->after('email');
            $table->foreignId('role_id')->nullable()->after('username')->constrained()->nullOnDelete();
            $table->foreignId('office_id')->nullable()->after('role_id')->constrained()->nullOnDelete();
            $table->string('contact_number')->nullable()->after('office_id');
            $table->string('status')->default('active')->after('contact_number');
        });

        Schema::create('maintenance_requests', function (Blueprint $table): void {
            $table->id();
            $table->string('request_number')->unique();
            $table->foreignId('office_id')->constrained()->restrictOnDelete();
            $table->foreignId('requested_by_user_id')->constrained('users')->restrictOnDelete();
            $table->foreignId('category_id')->constrained()->restrictOnDelete();
            $table->string('location_building');
            $table->string('room_area');
            $table->text('description');
            $table->string('urgency_level')->default('normal');
            $table->string('priority_level')->nullable();
            $table->string('current_status')->default('submitted')->index();
            $table->string('photo_path')->nullable();
            $table->dateTime('preferred_schedule')->nullable();
            $table->text('assessment_remarks')->nullable();
            $table->foreignId('assigned_to_user_id')->nullable()->constrained('users')->nullOnDelete();
            $table->dateTime('scheduled_at')->nullable();
            $table->dateTime('completion_date')->nullable();
            $table->timestamps();
        });

        Schema::create('request_status_logs', function (Blueprint $table): void {
            $table->id();
            $table->foreignId('request_id')->constrained('maintenance_requests')->cascadeOnDelete();
            $table->string('old_status')->nullable();
            $table->string('new_status');
            $table->text('remarks')->nullable();
            $table->foreignId('updated_by_user_id')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamps();
        });

        Schema::create('work_updates', function (Blueprint $table): void {
            $table->id();
            $table->foreignId('request_id')->constrained('maintenance_requests')->cascadeOnDelete();
            $table->foreignId('personnel_user_id')->constrained('users')->restrictOnDelete();
            $table->dateTime('start_time')->nullable();
            $table->dateTime('end_time')->nullable();
            $table->text('action_taken')->nullable();
            $table->text('remarks')->nullable();
            $table->timestamps();
        });

        Schema::create('materials_used', function (Blueprint $table): void {
            $table->id();
            $table->foreignId('request_id')->constrained('maintenance_requests')->cascadeOnDelete();
            $table->string('material_name');
            $table->decimal('quantity', 10, 2);
            $table->string('unit');
            $table->text('remarks')->nullable();
            $table->timestamps();
        });

        Schema::create('sms_logs', function (Blueprint $table): void {
            $table->id();
            $table->foreignId('request_id')->nullable()->constrained('maintenance_requests')->nullOnDelete();
            $table->string('recipient_number');
            $table->text('message');
            $table->string('event_type');
            $table->string('sending_status')->default('pending');
            $table->timestamps();
        });

        Schema::create('feedback', function (Blueprint $table): void {
            $table->id();
            $table->foreignId('request_id')->constrained('maintenance_requests')->cascadeOnDelete();
            $table->foreignId('confirmed_by_user_id')->constrained('users')->restrictOnDelete();
            $table->boolean('is_satisfactory');
            $table->unsignedTinyInteger('rating')->nullable();
            $table->text('remarks')->nullable();
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('feedback');
        Schema::dropIfExists('sms_logs');
        Schema::dropIfExists('materials_used');
        Schema::dropIfExists('work_updates');
        Schema::dropIfExists('request_status_logs');
        Schema::dropIfExists('maintenance_requests');

        Schema::table('users', function (Blueprint $table): void {
            $table->dropConstrainedForeignId('office_id');
            $table->dropConstrainedForeignId('role_id');
            $table->dropColumn([
                'employee_id',
                'username',
                'contact_number',
                'status',
            ]);
        });

        Schema::dropIfExists('categories');
        Schema::dropIfExists('offices');
        Schema::dropIfExists('roles');
    }
};
