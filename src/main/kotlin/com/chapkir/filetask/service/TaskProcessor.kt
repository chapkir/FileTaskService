package com.chapkir.filetask.service

import com.chapkir.filetask.entity.TaskEventEntity
import com.chapkir.filetask.entity.TaskStatus
import com.chapkir.filetask.repository.TaskEventRepository
import com.chapkir.filetask.repository.TaskRepository
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class TaskProcessor(
    private val taskRepository: TaskRepository,
    private val eventRepository: TaskEventRepository
) {
    @Async("taskExecutor")
    fun process(taskId: UUID) {
        val task = taskRepository.findById(taskId).orElse(null) ?: return

        if (task.status != TaskStatus.QUEUED) {
            return
        }

        changeStatus(
            taskId = task.id,
            oldStatus = task.status,
            newStatus = TaskStatus.RUNNING,
            message = "Task processing started"
        )

        try {
            Thread.sleep(3000)

            val currentTask = taskRepository.findById(taskId).orElse(null) ?: return

            if (currentTask.status == TaskStatus.CANCELLED) {
                return
            }

            if (currentTask.type.equals("FAIL", ignoreCase = true)) {
                throw RuntimeException("Task processing failed")
            }

            currentTask.status = TaskStatus.SUCCESS
            currentTask.result = "File processed successfully"
            currentTask.error = null
            currentTask.updatedAt = Instant.now()
            currentTask.finishedAt = Instant.now()

            taskRepository.save(currentTask)

            saveEvent(
                taskId = currentTask.id,
                oldStatus = TaskStatus.RUNNING.name,
                newStatus = TaskStatus.SUCCESS.name,
                message = "Task processed successfully"
            )
        } catch (exception: Exception) {
            val failedTask = taskRepository.findById(taskId).orElse(null) ?: return

            if (failedTask.status == TaskStatus.CANCELLED) {
                return
            }

            failedTask.status = TaskStatus.FAILED
            failedTask.result = null
            failedTask.error = exception.message ?: "Unknown processing error"
            failedTask.updatedAt = Instant.now()
            failedTask.finishedAt = Instant.now()

            taskRepository.save(failedTask)

            saveEvent(
                taskId = failedTask.id,
                oldStatus = TaskStatus.RUNNING.name,
                newStatus = TaskStatus.FAILED.name,
                message = failedTask.error ?: "Task processing failed"
            )
        }
    }

    private fun changeStatus(
        taskId: UUID,
        oldStatus: TaskStatus,
        newStatus: TaskStatus,
        message: String
    ) {
        val task = taskRepository.findById(taskId).orElse(null) ?: return

        task.status = newStatus
        task.updatedAt = Instant.now()

        if (newStatus == TaskStatus.RUNNING) {
            task.startedAt = Instant.now()
        }

        taskRepository.save(task)

        saveEvent(
            taskId = taskId,
            oldStatus = oldStatus.name,
            newStatus = newStatus.name,
            message = message
        )
    }

    private fun saveEvent(
        taskId: UUID,
        oldStatus: String?,
        newStatus: String,
        message: String
    ) {
        eventRepository.save(
            TaskEventEntity(
                taskId = taskId,
                oldStatus = oldStatus,
                newStatus = newStatus,
                message = message,
                createdAt = Instant.now()
            )
        )
    }
}