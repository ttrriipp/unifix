<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\MaintenanceRequest;
use Illuminate\Http\Request;

class ReportController extends Controller
{
    public function requests(Request $request)
    {
        $filters = $request->validate([
            'date_from' => ['nullable', 'date'],
            'date_to' => ['nullable', 'date'],
            'office_id' => ['nullable', 'integer'],
            'category_id' => ['nullable', 'integer'],
            'status' => ['nullable', 'string'],
            'priority' => ['nullable', 'string'],
            'personnel_id' => ['nullable', 'integer'],
        ]);

        $requests = MaintenanceRequest::query()
            ->with(['office', 'category', 'requestedBy', 'assignedTo', 'workUpdates', 'materialsUsed', 'feedback'])
            ->when($filters['date_from'] ?? null, fn ($query, $date) => $query->whereDate('created_at', '>=', $date))
            ->when($filters['date_to'] ?? null, fn ($query, $date) => $query->whereDate('created_at', '<=', $date))
            ->when($filters['office_id'] ?? null, fn ($query, $officeId) => $query->where('office_id', $officeId))
            ->when($filters['category_id'] ?? null, fn ($query, $categoryId) => $query->where('category_id', $categoryId))
            ->when($filters['status'] ?? null, fn ($query, $status) => $query->where('current_status', $status))
            ->when($filters['priority'] ?? null, fn ($query, $priority) => $query->where('priority_level', $priority))
            ->when($filters['personnel_id'] ?? null, fn ($query, $personnelId) => $query->where('assigned_to_user_id', $personnelId))
            ->orderByDesc('created_at')
            ->get();

        return response()->json([
            'data' => $requests->map(fn (MaintenanceRequest $maintenanceRequest): array => $this->reportPayload($maintenanceRequest)),
        ]);
    }

    public function export(Request $request)
    {
        $filters = $request->validate([
            'date_from' => ['nullable', 'date'],
            'date_to' => ['nullable', 'date'],
            'office_id' => ['nullable', 'integer'],
            'category_id' => ['nullable', 'integer'],
            'status' => ['nullable', 'string'],
            'priority' => ['nullable', 'string'],
            'personnel_id' => ['nullable', 'integer'],
        ]);

        $requests = MaintenanceRequest::query()
            ->with(['office', 'category', 'requestedBy', 'assignedTo', 'workUpdates', 'materialsUsed', 'feedback'])
            ->when($filters['date_from'] ?? null, fn ($query, $date) => $query->whereDate('created_at', '>=', $date))
            ->when($filters['date_to'] ?? null, fn ($query, $date) => $query->whereDate('created_at', '<=', $date))
            ->when($filters['office_id'] ?? null, fn ($query, $officeId) => $query->where('office_id', $officeId))
            ->when($filters['category_id'] ?? null, fn ($query, $categoryId) => $query->where('category_id', $categoryId))
            ->when($filters['status'] ?? null, fn ($query, $status) => $query->where('current_status', $status))
            ->when($filters['priority'] ?? null, fn ($query, $priority) => $query->where('priority_level', $priority))
            ->when($filters['personnel_id'] ?? null, fn ($query, $personnelId) => $query->where('assigned_to_user_id', $personnelId))
            ->orderByDesc('created_at')
            ->get();

        $csv = "Request Number,Office,Category,Requested By,Status,Priority,Location,Room/Area,Description,Assigned To,Scheduled At,Completion Date,Action Taken,Materials,Feedback Rating,Feedback Remarks\n";

        foreach ($requests as $req) {
            $actionTaken = $req->workUpdates->pluck('action_taken')->filter()->implode('; ');
            $materials = $req->materialsUsed->map(fn ($m) => "{$m->material_name} ({$m->quantity} {$m->unit})")->implode('; ');
            $feedback = $req->feedback->sortByDesc('created_at')->first();

            $csv .= implode(',', [
                $this->csvEscape($req->request_number),
                $this->csvEscape($req->office?->name),
                $this->csvEscape($req->category?->name),
                $this->csvEscape($req->requestedBy?->name),
                $this->csvEscape($req->current_status),
                $this->csvEscape($req->priority_level ?? $req->urgency_level),
                $this->csvEscape($req->location_building),
                $this->csvEscape($req->room_area),
                $this->csvEscape($req->description),
                $this->csvEscape($req->assignedTo?->name),
                $this->csvEscape($req->scheduled_at?->format('Y-m-d H:i')),
                $this->csvEscape($req->completion_date?->format('Y-m-d H:i')),
                $this->csvEscape($actionTaken),
                $this->csvEscape($materials),
                $this->csvEscape($feedback?->rating),
                $this->csvEscape($feedback?->remarks),
            ]) . "\n";
        }

        return response($csv, 200, [
            'Content-Type' => 'text/csv',
            'Content-Disposition' => 'attachment; filename="maintenance_report_' . now()->format('Y-m-d') . '.csv"',
        ]);
    }

    private function csvEscape(?string $value): string
    {
        if ($value === null || $value === '') {
            return '';
        }
        return '"' . str_replace('"', '""', $value) . '"';
    }

    private function reportPayload(MaintenanceRequest $maintenanceRequest): array
    {
        $feedback = $maintenanceRequest->feedback->sortByDesc('created_at')->first();
        $actionTaken = $maintenanceRequest->workUpdates
            ->pluck('action_taken')
            ->filter()
            ->implode("\n");

        return [
            'id' => $maintenanceRequest->id,
            'request_number' => $maintenanceRequest->request_number,
            'office' => $maintenanceRequest->office?->name,
            'category' => $maintenanceRequest->category?->name,
            'requested_by' => $maintenanceRequest->requestedBy?->name,
            'assigned_to' => $maintenanceRequest->assignedTo?->name,
            'location_building' => $maintenanceRequest->location_building,
            'room_area' => $maintenanceRequest->room_area,
            'description' => $maintenanceRequest->description,
            'status' => $maintenanceRequest->current_status,
            'priority' => $maintenanceRequest->priority_level,
            'urgency' => $maintenanceRequest->urgency_level,
            'created_at' => $maintenanceRequest->created_at?->toISOString(),
            'scheduled_at' => $maintenanceRequest->scheduled_at?->toISOString(),
            'completion_date' => $maintenanceRequest->completion_date?->toISOString(),
            'action_taken' => $actionTaken,
            'materials' => $maintenanceRequest->materialsUsed->map(fn ($material): array => [
                'material_name' => $material->material_name,
                'quantity' => (float) $material->quantity,
                'unit' => $material->unit,
                'remarks' => $material->remarks,
            ])->values(),
            'feedback' => $feedback ? [
                'is_satisfactory' => $feedback->is_satisfactory,
                'rating' => $feedback->rating,
                'remarks' => $feedback->remarks,
            ] : null,
        ];
    }
}
