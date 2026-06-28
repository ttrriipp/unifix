package com.example.unifix.ui.app

import com.example.unifix.data.request.GesuQueueItem
import com.example.unifix.data.request.PersonnelOption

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
            assignedToId = null,
            assignedToName = null,
            scheduledAt = null,
            createdAt = null,
        ),
        GesuQueueItem(
            id = 3,
            requestNumber = "MR-2026-0003",
            office = "Administration Office",
            category = "Building / Classroom / Structural",
            requestedBy = "Office PIC",
            locationBuilding = "Administration Building",
            roomArea = "Lobby",
            description = "Door hinge needs replacement.",
            urgencyLevel = "normal",
            priorityLevel = "high",
            currentStatus = "assessed",
            assessmentRemarks = "Ready for morning assignment.",
            assignedToId = null,
            assignedToName = null,
            scheduledAt = null,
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
            assignedToId = null,
            assignedToName = null,
            scheduledAt = null,
            createdAt = null,
        ),
    )
}

internal fun previewPersonnelOptions(): List<PersonnelOption> {
    return listOf(
        PersonnelOption(
            id = 7,
            name = "Juan C. Dela Cruz",
            office = "General Services Unit",
            contactNumber = "09175552001",
            specialization = "electrician",
        ),
        PersonnelOption(
            id = 8,
            name = "Pedro M. Bautista",
            office = "General Services Unit",
            contactNumber = "09175552002",
            specialization = "plumber",
        ),
    )
}
