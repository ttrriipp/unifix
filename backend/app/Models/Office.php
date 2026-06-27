<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Attributes\Fillable;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

#[Fillable(['name', 'building', 'contact_person', 'contact_number', 'status'])]
class Office extends Model
{
    public function users(): HasMany
    {
        return $this->hasMany(User::class);
    }
}
