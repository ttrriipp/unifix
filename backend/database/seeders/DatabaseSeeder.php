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

        // ─── Roles ───────────────────────────────────────────────────────────────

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

        // ─── Offices ─────────────────────────────────────────────────────────────

        $offices = [
            ['name' => 'General Services Unit', 'building' => 'Administration Building', 'contact_person' => 'Mario D. Santos', 'contact_number' => '09171234001'],
            ['name' => 'College of Engineering and Architecture', 'building' => 'CEA Building', 'contact_person' => 'Elena R. Cruz', 'contact_number' => '09171234002'],
            ['name' => 'College of Information and Communications Technology', 'building' => 'CICT Building', 'contact_person' => 'Roberto M. Flores', 'contact_number' => '09171234003'],
            ['name' => 'College of Arts and Sciences', 'building' => 'CAS Building', 'contact_person' => 'Maria T. Reyes', 'contact_number' => '09171234004'],
            ['name' => 'College of Business and Accountancy', 'building' => 'CBA Building', 'contact_person' => 'Jose P. Garcia', 'contact_number' => '09171234005'],
            ['name' => 'Administration Office', 'building' => 'Administration Building', 'contact_person' => 'Ana L. Mendoza', 'contact_number' => '09171234006'],
            ['name' => 'Registrar Office', 'building' => 'Administration Building', 'contact_person' => 'Carlos S. Ramos', 'contact_number' => '09171234007'],
            ['name' => 'Library', 'building' => 'Library Building', 'contact_person' => 'Patricia V. Lim', 'contact_number' => '09171234008'],
        ];

        foreach ($offices as $office) {
            DB::table('offices')->updateOrInsert(
                ['name' => $office['name']],
                [...$office, 'status' => 'active', 'updated_at' => $now, 'created_at' => $now],
            );
        }

        // ─── Categories ──────────────────────────────────────────────────────────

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

        // ─── Users ───────────────────────────────────────────────────────────────

        $roleIds = DB::table('roles')->pluck('id', 'name');
        $officeIds = DB::table('offices')->pluck('id', 'name');
        $password = Hash::make('password');

        $users = [
            // Admin
            [
                'name' => 'Mario D. Santos',
                'email' => 'mario.santos@bpsu.edu.ph',
                'employee_id' => 'BPSU-2020-0001',
                'username' => 'admin',
                'role_id' => $roleIds['admin'],
                'office_id' => $officeIds['General Services Unit'],
                'contact_number' => '09175551001',
            ],
            // GESU Coordinator (Foreman)
            [
                'name' => 'Ricardo B. Torres',
                'email' => 'ricardo.torres@bpsu.edu.ph',
                'employee_id' => 'BPSU-2019-0045',
                'username' => 'gesu',
                'role_id' => $roleIds['gesu'],
                'office_id' => $officeIds['General Services Unit'],
                'contact_number' => '09175551002',
            ],
            // GESU Staff
            [
                'name' => 'Fernando A. Villanueva',
                'email' => 'fernando.villanueva@bpsu.edu.ph',
                'employee_id' => 'BPSU-2021-0012',
                'username' => 'gesu2',
                'role_id' => $roleIds['gesu'],
                'office_id' => $officeIds['General Services Unit'],
                'contact_number' => '09175551003',
            ],
            // Maintenance Personnel - Electrician
            [
                'name' => 'Juan C. Dela Cruz',
                'email' => 'juan.delacruz@bpsu.edu.ph',
                'employee_id' => 'BPSU-2018-0078',
                'username' => 'personnel',
                'role_id' => $roleIds['personnel'],
                'office_id' => $officeIds['General Services Unit'],
                'contact_number' => '09175552001',
                'specialization' => 'electrician',
            ],
            // Maintenance Personnel - Plumber
            [
                'name' => 'Pedro M. Bautista',
                'email' => 'pedro.bautista@bpsu.edu.ph',
                'employee_id' => 'BPSU-2019-0092',
                'username' => 'personnel2',
                'role_id' => $roleIds['personnel'],
                'office_id' => $officeIds['General Services Unit'],
                'contact_number' => '09175552002',
                'specialization' => 'plumber',
            ],
            // Maintenance Personnel - Carpenter
            [
                'name' => 'Miguel R. Aquino',
                'email' => 'miguel.aquino@bpsu.edu.ph',
                'employee_id' => 'BPSU-2020-0056',
                'username' => 'personnel3',
                'role_id' => $roleIds['personnel'],
                'office_id' => $officeIds['General Services Unit'],
                'contact_number' => '09175552003',
                'specialization' => 'carpenter',
            ],
            // PIC - CEA
            [
                'name' => 'Elena R. Cruz',
                'email' => 'elena.cruz@bpsu.edu.ph',
                'employee_id' => 'BPSU-2017-0034',
                'username' => 'pic',
                'role_id' => $roleIds['pic'],
                'office_id' => $officeIds['College of Engineering and Architecture'],
                'contact_number' => '09175553001',
            ],
            // PIC - CICT
            [
                'name' => 'Roberto M. Flores',
                'email' => 'roberto.flores@bpsu.edu.ph',
                'employee_id' => 'BPSU-2018-0023',
                'username' => 'pic2',
                'role_id' => $roleIds['pic'],
                'office_id' => $officeIds['College of Information and Communications Technology'],
                'contact_number' => '09175553002',
            ],
            // PIC - CAS
            [
                'name' => 'Maria T. Reyes',
                'email' => 'maria.reyes@bpsu.edu.ph',
                'employee_id' => 'BPSU-2016-0067',
                'username' => 'pic3',
                'role_id' => $roleIds['pic'],
                'office_id' => $officeIds['College of Arts and Sciences'],
                'contact_number' => '09175553003',
            ],
            // PIC - CBA
            [
                'name' => 'Jose P. Garcia',
                'email' => 'jose.garcia@bpsu.edu.ph',
                'employee_id' => 'BPSU-2019-0011',
                'username' => 'pic4',
                'role_id' => $roleIds['pic'],
                'office_id' => $officeIds['College of Business and Accountancy'],
                'contact_number' => '09175553004',
            ],
        ];

        foreach ($users as $userData) {
            User::query()->updateOrCreate(
                ['username' => $userData['username']],
                [...$userData, 'password' => $password, 'status' => 'active'],
            );
        }

        // ─── Personnel Office Assignments ────────────────────────────────────────
        // Assign personnel to the offices they serve

        $personnelUsers = User::query()
            ->whereHas('role', fn ($q) => $q->where('name', 'personnel'))
            ->get()
            ->keyBy('username');

        $officeAssignments = [
            'personnel' => ['College of Engineering and Architecture', 'College of Information and Communications Technology', 'Administration Office'],
            'personnel2' => ['College of Engineering and Architecture', 'College of Arts and Sciences', 'Library'],
            'personnel3' => ['College of Business and Accountancy', 'College of Arts and Sciences', 'Registrar Office', 'Administration Office'],
        ];

        foreach ($officeAssignments as $username => $officeNames) {
            $user = $personnelUsers->get($username);
            if ($user) {
                $assignedOfficeIds = collect($officeNames)
                    ->map(fn ($name) => $officeIds->get($name))
                    ->filter()
                    ->all();
                $user->servedOffices()->syncWithoutDetaching($assignedOfficeIds);
            }
        }
    }
}
