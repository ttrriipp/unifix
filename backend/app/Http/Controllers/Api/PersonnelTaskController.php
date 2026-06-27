<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\MaintenanceRequest;
use Illuminate\Http\Request;

class PersonnelTaskController extends Controller
{
    public function index(Request $request)
    {
        $tasks = MaintenanceRequest::query()
            ->with(['office', 'category'])
            ->where('assigned_to_user_id', $request->user()->id)
            ->whereIn('current_status', ['scheduled', 'in_progress'])
            ->orderBy('scheduled_at')
            ->get();

        return response()->json([
            'data' => $tasks->map(fn (MaintenanceRequest $maintenanceRequest): array => [
                'id' => $maintenanceRequest->id,
                'request_number' => $maintenanceRequest->request_number,
                'office' => $maintenanceRequest->office?->name,
                'category' => $maintenanceRequest->category?->name,
                'location_building' => $maintenanceRequest->location_building,
                'room_area' => $maintenanceRequest->room_area,
                'description' => $maintenanceRequest->description,
                'priority_level' => $maintenanceRequest->priority_level,
                'current_status' => $maintenanceRequest->current_status,
                'scheduled_at' => $maintenanceRequest->scheduled_at?->toISOString(),
            ]),
        ]);
    }
}
