<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Category;
use App\Models\Office;

class MasterDataController extends Controller
{
    public function offices()
    {
        return response()->json([
            'data' => Office::query()
                ->where('status', 'active')
                ->orderBy('name')
                ->get(['id', 'name', 'building', 'contact_person', 'contact_number', 'status']),
        ]);
    }

    public function categories()
    {
        return response()->json([
            'data' => Category::query()
                ->where('status', 'active')
                ->orderBy('name')
                ->get(['id', 'name', 'description', 'status']),
        ]);
    }
}
