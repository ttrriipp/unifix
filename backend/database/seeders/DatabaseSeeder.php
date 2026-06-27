<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

class DatabaseSeeder extends Seeder
{
    use WithoutModelEvents;

    /**
     * Seed the application's database.
     */
    public function run(): void
    {
        $now = now();

        $roles = [
            'admin' => 'System administrator for users, master data, and reports.',
            'gesu' => 'GESU staff or foreman who assesses, queues, schedules, and monitors work.',
            'personnel' => 'Maintenance personnel assigned to complete maintenance work.',
            'pic' => 'Office representative authorized to submit and confirm requests.',
        ];

        foreach ($roles as $name => $description) {
            DB::table('roles')->updateOrInsert(
                ['name' => $name],
                ['description' => $description, 'updated_at' => $now, 'created_at' => $now],
            );
        }

        $offices = [
            ['name' => 'General Services Unit', 'building' => 'Administration Building', 'contact_person' => 'GESU Office', 'contact_number' => '09000000001'],
            ['name' => 'College of Engineering and Architecture', 'building' => 'CEA Building', 'contact_person' => 'CEA Office PIC', 'contact_number' => '09000000002'],
        ];

        foreach ($offices as $office) {
            DB::table('offices')->updateOrInsert(
                ['name' => $office['name']],
                [...$office, 'status' => 'active', 'updated_at' => $now, 'created_at' => $now],
            );
        }

        foreach ([
            'Electrical',
            'Plumbing / Water / Sanitation',
            'Building / Classroom / Structural',
            'HVAC / Air-conditioning',
            'Furniture / Equipment',
            'Grounds / Landscaping',
            'Janitorial / Cleaning',
            'Pick-up / Transfer / Hauling',
            'Others',
        ] as $categoryName) {
            DB::table('categories')->updateOrInsert(
                ['name' => $categoryName],
                ['description' => null, 'status' => 'active', 'updated_at' => $now, 'created_at' => $now],
            );
        }

        $roleIds = DB::table('roles')->pluck('id', 'name');
        $officeIds = DB::table('offices')->pluck('id', 'name');

        $sampleUsers = [
            ['name' => 'System Admin', 'email' => 'admin@example.test', 'employee_id' => 'BPSU-ADMIN-001', 'username' => 'admin', 'role_id' => $roleIds['admin'], 'office_id' => $officeIds['General Services Unit'], 'contact_number' => '09000001001'],
            ['name' => 'GESU Foreman', 'email' => 'gesu@example.test', 'employee_id' => 'BPSU-GESU-001', 'username' => 'gesu', 'role_id' => $roleIds['gesu'], 'office_id' => $officeIds['General Services Unit'], 'contact_number' => '09000001002'],
            ['name' => 'Maintenance Personnel', 'email' => 'personnel@example.test', 'employee_id' => 'BPSU-MP-001', 'username' => 'personnel', 'role_id' => $roleIds['personnel'], 'office_id' => $officeIds['General Services Unit'], 'contact_number' => '09000001003'],
            ['name' => 'Office PIC', 'email' => 'pic@example.test', 'employee_id' => 'BPSU-PIC-001', 'username' => 'pic', 'role_id' => $roleIds['pic'], 'office_id' => $officeIds['College of Engineering and Architecture'], 'contact_number' => '09000001004'],
        ];

        foreach ($sampleUsers as $sampleUser) {
            User::query()->updateOrCreate(
                ['username' => $sampleUser['username']],
                [...$sampleUser, 'password' => Hash::make('password'), 'status' => 'active'],
            );
        }
    }
}
