package com.example.unifix.ui.app

import com.example.unifix.data.request.GesuQueueItem

internal fun previewQueue(): List<GesuQueueItem> {
    return listOf(
        GesuQueueItem(
            id = 1,
            requestNumber = "MR-2026-0002",
            office = "College of Engineering and Architecture",
            category = "Electrical",
            requestedBy = "Office PIC",
            locationBuilding = "CEA Building",
            roomArea = "Room 201",
            description = "Light fixture is flickering.",
            urgencyLevel = "normal",
            priorityLevel = "emergency",
            currentStatus = "received",
            assessmentRemarks = null,
            createdAt = null,
        ),
        GesuQueueItem(
            id = 2,
            requestNumber = "MR-2026-0001",
            office = "General Services Unit",
            category = "Building / Classroom / Structural",
            requestedBy = "Office PIC",
            locationBuilding = "Administration Building",
            roomArea = "Lobby",
            description = "Door hinge needs replacement.",
            urgencyLevel = "normal",
            priorityLevel = "normal",
            currentStatus = "submitted",
            assessmentRemarks = null,
            createdAt = null,
        ),
    )
}
