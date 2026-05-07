package com.chapkir.filetask.service

import com.chapkir.filetask.entity.TaskEventEntity
import com.chapkir.filetask.entity.TaskStatus
import com.chapkir.filetask.repository.TaskEventRepository
import com.chapkir.filetask.repository.TaskRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
class StuckTaskScheduler(
    private val taskRepository: TaskRepository,
    private val eventRepository: TaskEventRepository,

    @Value("\${app.task.stuck-timeout-minutes:5}")
    private val stuckTimeoutMinutes: Long
) {
    @Scheduled(fixedRate = 60_000)
    @Transactional
    fun restoreStuckTasks() {
        val borderTime = Instant.now().minus(stuckTimeoutMinutes, ChronoUnit.MINUTES)

        val stuckTasks = taskRepository.findByStatusAndUpdatedAtBefore(
            status = TaskStatus.RUNNING,
            updatedAt = borderTime
        )

        stuckTasks.forEach { task ->
            task.status = TaskStatus.QUEUED
            task.startedAt = null
            task.updatedAt = Instant.now()

            taskRepository.save(task)

            eventRepository.save(
                TaskEventEntity(
                    taskId = task.id,
                    oldStatus = TaskStatus.RUNNING.name,
                    newStatus = TaskStatus.QUEUED.name,
                    message = "Stuck task restored to queue",
                    createdAt = Instant.now()
                )
            )
        }
    }
}