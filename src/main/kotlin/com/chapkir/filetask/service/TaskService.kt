package com.chapkir.filetask.service

import com.chapkir.filetask.dto.CreateTaskRequest
import com.chapkir.filetask.dto.TaskEventResponse
import com.chapkir.filetask.dto.TaskResponse
import com.chapkir.filetask.entity.TaskEntity
import com.chapkir.filetask.entity.TaskEventEntity
import com.chapkir.filetask.entity.TaskStatus
import com.chapkir.filetask.repository.TaskEventRepository
import com.chapkir.filetask.repository.TaskRepository
import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class TaskService(
    private val taskRepository: TaskRepository,
    private val eventRepository: TaskEventRepository,
    private val taskProcessor: TaskProcessor
) {
    @Transactional
    fun create(request: CreateTaskRequest): TaskResponse {
        validateCreateRequest(request)

        val now = Instant.now()

        val task = TaskEntity(
            type = request.type,
            filePath = request.filePath,
            metadata = request.metadata,
            status = TaskStatus.QUEUED,
            priority = request.priority,
            createdAt = now,
            updatedAt = now
        )

        val saved = taskRepository.save(task)

        saveEvent(
            taskId = saved.id,
            oldStatus = null,
            newStatus = TaskStatus.QUEUED.name,
            message = "Task created"
        )

        taskProcessor.process(saved.id)

        return saved.toResponse()
    }

    fun findById(id: UUID): TaskResponse {
        return getEntity(id).toResponse()
    }

    fun findAll(
        status: String?,
        type: String?,
        createdFrom: Instant?,
        createdTo: Instant?,
        pageable: Pageable
    ): Page<TaskResponse> {
        val specification = Specification<TaskEntity> { root, _, criteriaBuilder ->
            val predicates = mutableListOf<Predicate>()

            if (!status.isNullOrBlank()) {
                predicates.add(
                    criteriaBuilder.equal(
                        root.get<TaskStatus>("status"),
                        TaskStatus.valueOf(status.uppercase())
                    )
                )
            }

            if (!type.isNullOrBlank()) {
                predicates.add(criteriaBuilder.equal(root.get<String>("type"), type))
            }

            if (createdFrom != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), createdFrom))
            }

            if (createdTo != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), createdTo))
            }

            criteriaBuilder.and(*predicates.toTypedArray())
        }

        return taskRepository.findAll(specification, pageable)
            .map { it.toResponse() }
    }

    fun findEvents(id: UUID): List<TaskEventResponse> {
        return eventRepository.findByTaskIdOrderByCreatedAtAsc(id)
            .map { it.toResponse() }
    }

    @Transactional
    fun cancel(id: UUID): TaskResponse {
        val task = getEntity(id)

        if (
            task.status == TaskStatus.SUCCESS ||
            task.status == TaskStatus.FAILED ||
            task.status == TaskStatus.CANCELLED
        ) {
            throw IllegalStateException("Task cannot be cancelled")
        }

        val oldStatus = task.status

        task.status = TaskStatus.CANCELLED
        task.updatedAt = Instant.now()
        task.finishedAt = Instant.now()

        val saved = taskRepository.save(task)

        saveEvent(
            taskId = saved.id,
            oldStatus = oldStatus.name,
            newStatus = TaskStatus.CANCELLED.name,
            message = "Task cancelled"
        )

        return saved.toResponse()
    }

    @Transactional
    fun retry(id: UUID): TaskResponse {
        val task = getEntity(id)

        if (task.status != TaskStatus.FAILED) {
            throw IllegalStateException("Only FAILED task can be retried")
        }

        task.status = TaskStatus.QUEUED
        task.result = null
        task.error = null
        task.startedAt = null
        task.finishedAt = null
        task.updatedAt = Instant.now()

        val saved = taskRepository.save(task)

        saveEvent(
            taskId = saved.id,
            oldStatus = TaskStatus.FAILED.name,
            newStatus = TaskStatus.QUEUED.name,
            message = "Task retry"
        )

        taskProcessor.process(saved.id)

        return saved.toResponse()
    }

    fun processQueuedTasks(): Map<String, Int> {
        val tasks = taskRepository.findByStatusOrderByPriorityDescCreatedAtAsc(TaskStatus.QUEUED)

        tasks.forEach {
            taskProcessor.process(it.id)
        }

        return mapOf("queued" to tasks.size)
    }

    private fun validateCreateRequest(request: CreateTaskRequest) {
        if (request.type.isBlank()) {
            throw IllegalArgumentException("Task type is required")
        }

        if (request.priority < 0) {
            throw IllegalArgumentException("Priority cannot be negative")
        }
    }

    private fun getEntity(id: UUID): TaskEntity {
        return taskRepository.findById(id)
            .orElseThrow { NoSuchElementException("Task not found") }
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

    private fun TaskEntity.toResponse(): TaskResponse {
        return TaskResponse(
            id = id,
            type = type,
            filePath = filePath,
            metadata = metadata,
            status = status.name,
            result = result,
            error = error,
            priority = priority,
            createdAt = createdAt,
            updatedAt = updatedAt,
            startedAt = startedAt,
            finishedAt = finishedAt
        )
    }

    private fun TaskEventEntity.toResponse(): TaskEventResponse {
        return TaskEventResponse(
            id = id!!,
            taskId = taskId,
            oldStatus = oldStatus,
            newStatus = newStatus,
            message = message,
            createdAt = createdAt
        )
    }
}