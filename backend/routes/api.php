<?php

use App\Http\Controllers\Api\AdminMasterDataController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\GesuRequestController;
use App\Http\Controllers\Api\MaintenanceRequestController;
use App\Http\Controllers\Api\MasterDataController;
use App\Http\Controllers\Api\PersonnelTaskController;
use App\Http\Controllers\Api\PicFeedbackController;
use App\Http\Controllers\Api\ReportController;
use Illuminate\Support\Facades\Route;

Route::prefix('v1')->group(function (): void {
    Route::get('/health', function () {
        return response()->json([
            'status' => 'ok',
            'service' => 'bpsu-maintenance-api',
        ]);
    });

    Route::post('/auth/login', [AuthController::class, 'login']);

    Route::middleware('auth:sanctum')->group(function (): void {
        Route::get('/me', [AuthController::class, 'me']);
        Route::post('/auth/logout', [AuthController::class, 'logout']);
        Route::get('/offices', [MasterDataController::class, 'offices']);
        Route::get('/categories', [MasterDataController::class, 'categories']);
    });

    Route::middleware(['auth:sanctum', 'role:admin'])->prefix('admin')->group(function (): void {
        Route::get('/health', function () {
            return response()->json([
                'status' => 'ok',
                'area' => 'admin',
            ]);
        });

        Route::get('/users', [AdminMasterDataController::class, 'users']);
        Route::post('/users', [AdminMasterDataController::class, 'storeUser']);
        Route::patch('/users/{user}', [AdminMasterDataController::class, 'updateUser']);
        Route::post('/offices', [AdminMasterDataController::class, 'storeOffice']);
        Route::patch('/offices/{office}', [AdminMasterDataController::class, 'updateOffice']);
        Route::post('/categories', [AdminMasterDataController::class, 'storeCategory']);
        Route::patch('/categories/{category}', [AdminMasterDataController::class, 'updateCategory']);
    });

    Route::middleware(['auth:sanctum', 'role:pic'])->prefix('pic')->group(function (): void {
        Route::post('/requests/{maintenanceRequest}/confirm', [PicFeedbackController::class, 'confirm']);
        Route::post('/requests/{maintenanceRequest}/reopen', [PicFeedbackController::class, 'reopen']);
    });

    Route::middleware(['auth:sanctum', 'role:pic'])->group(function (): void {
        Route::get('/requests', [MaintenanceRequestController::class, 'index']);
        Route::post('/requests', [MaintenanceRequestController::class, 'store']);
    });

    Route::middleware(['auth:sanctum', 'role:gesu'])->prefix('gesu')->group(function (): void {
        Route::get('/personnel', [GesuRequestController::class, 'personnel']);
        Route::get('/requests/queue', [GesuRequestController::class, 'queue']);
        Route::patch('/requests/{maintenanceRequest}/receive', [GesuRequestController::class, 'receive']);
        Route::patch('/requests/{maintenanceRequest}/assessment', [GesuRequestController::class, 'assess']);
        Route::patch('/requests/{maintenanceRequest}/schedule', [GesuRequestController::class, 'schedule']);
    });

    Route::middleware(['auth:sanctum', 'role:personnel'])->prefix('personnel')->group(function (): void {
        Route::get('/tasks', [PersonnelTaskController::class, 'index']);
        Route::patch('/tasks/{maintenanceRequest}/start', [PersonnelTaskController::class, 'start']);
        Route::post('/tasks/{maintenanceRequest}/work-updates', [PersonnelTaskController::class, 'storeWorkUpdate']);
        Route::patch('/tasks/{maintenanceRequest}/complete', [PersonnelTaskController::class, 'complete']);
    });

    Route::middleware(['auth:sanctum', 'role:gesu,admin'])->prefix('reports')->group(function (): void {
        Route::get('/requests', [ReportController::class, 'requests']);
        Route::get('/requests/export', [ReportController::class, 'export']);
    });
});
