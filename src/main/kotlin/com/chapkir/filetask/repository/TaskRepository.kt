package com.chapkir.filetask.repository

import com.chapkir.filetask.entity.TaskEntity
import com.chapkir.filetask.entity.TaskStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.time.Instant
import java.util.UUID

interface TaskRepository :
    JpaRepository<TaskEntity, UUID>,
    JpaSpecificationExecutor<TaskEntity> {

    fun findByStatusOrderByPriorityDescCreatedAtAsc(
        status: TaskStatus
    ): List<TaskEntity>

    fun findByStatusAndUpdatedAtBefore(
        status: TaskStatus,
        updatedAt: Instant
    ): List<TaskEntity>
}