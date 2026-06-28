<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Attributes\Fillable;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

#[Fillable(['request_id', 'confirmed_by_user_id', 'is_satisfactory', 'rating', 'remarks'])]
class Feedback extends Model
{
    protected $table = 'feedback';

    protected function casts(): array
    {
        return [
            'is_satisfactory' => 'boolean',
            'rating' => 'integer',
        ];
    }

    public function request(): BelongsTo
    {
        return $this->belongsTo(MaintenanceRequest::class, 'request_id');
    }

    public function confirmedBy(): BelongsTo
    {
        return $this->belongsTo(User::class, 'confirmed_by_user_id');
    }
}
