package com.chapkir.filetask.dto

import java.time.Instant
import java.util.UUID

data class CreateTaskRequest(
    val type: String,
    val filePath: String? = null,
    val metadata: String? = null,
    val priority: Int = 0
)

data class TaskResponse(
    val id: UUID,
    val type: String,
    val filePath: String?,
    val metadata: String?,
    val status: String,
    val result: String?,
    val error: String?,
    val priority: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
    val startedAt: Instant?,
    val finishedAt: Instant?
)

data class TaskEventResponse(
    val id: Long,
    val taskId: UUID,
    val oldStatus: String?,
    val newStatus: String,
    val message: String?,
    val createdAt: Instant
)

data class ErrorResponse(
    val message: String
)