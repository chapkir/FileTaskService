package com.chapkir.filetask.controller

import com.chapkir.filetask.dto.CreateTaskRequest
import com.chapkir.filetask.dto.ErrorResponse
import com.chapkir.filetask.service.TaskService
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.util.UUID

@RestController
class TaskController(
    private val service: TaskService
) {
    @GetMapping("/health")
    fun health(): Map<String, String> {
        return mapOf("status" to "UP")
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: CreateTaskRequest
    ) = service.create(request)

    @GetMapping("/tasks/{id}")
    fun findById(
        @PathVariable id: UUID
    ) = service.findById(id)

    @GetMapping("/tasks")
    fun findAll(
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) type: String?,
        @RequestParam(required = false) createdFrom: Instant?,
        @RequestParam(required = false) createdTo: Instant?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortDirection: String
    ) = service.findAll(
        status = status,
        type = type,
        createdFrom = createdFrom,
        createdTo = createdTo,
        pageable = PageRequest.of(
            page.coerceAtLeast(0),
            size.coerceIn(1, 100),
            Sort.by(
                if (sortDirection.equals("asc", ignoreCase = true)) {
                    Sort.Direction.ASC
                } else {
                    Sort.Direction.DESC
                },
                sortBy
            )
        )
    )

    @PostMapping("/tasks/{id}/cancel")
    fun cancel(
        @PathVariable id: UUID
    ) = service.cancel(id)

    @PostMapping("/tasks/{id}/retry")
    fun retry(
        @PathVariable id: UUID
    ) = service.retry(id)

    @PostMapping("/tasks/process")
    fun processQueuedTasks() = service.processQueuedTasks()

    @GetMapping("/tasks/{id}/events")
    fun events(
        @PathVariable id: UUID
    ) = service.findEvents(id)

    @ExceptionHandler(IllegalArgumentException::class, IllegalStateException::class)
    fun badRequest(exception: RuntimeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .badRequest()
            .body(ErrorResponse(exception.message ?: "Bad request"))
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun notFound(exception: NoSuchElementException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(exception.message ?: "Not found"))
    }
}