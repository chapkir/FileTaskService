package com.chapkir.filetask.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "tasks")
class TaskEntity(
    @Id
    var id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var type: String = "",

    @Column(name = "file_path")
    var filePath: String? = null,

    @Column
    var metadata: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: TaskStatus = TaskStatus.QUEUED,

    @Column
    var result: String? = null,

    @Column
    var error: String? = null,

    @Column(nullable = false)
    var priority: Int = 0,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),

    @Column(name = "started_at")
    var startedAt: Instant? = null,

    @Column(name = "finished_at")
    var finishedAt: Instant? = null
)