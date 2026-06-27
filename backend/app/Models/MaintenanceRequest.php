<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Attributes\Fillable;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

#[Fillable([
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
])]
class MaintenanceRequest extends Model
{
    protected function casts(): array
    {
        return [
            'preferred_schedule' => 'datetime',
            'scheduled_at' => 'datetime',
        ];
    }

    public function office(): BelongsTo
    {
        return $this->belongsTo(Office::class);
    }

    public function category(): BelongsTo
    {
        return $this->belongsTo(Category::class);
    }

    public function requestedBy(): BelongsTo
    {
        return $this->belongsTo(User::class, 'requested_by_user_id');
    }

    public function assignedTo(): BelongsTo
    {
        return $this->belongsTo(User::class, 'assigned_to_user_id');
    }

    public function statusLogs(): HasMany
    {
        return $this->hasMany(RequestStatusLog::class, 'request_id');
    }
}
