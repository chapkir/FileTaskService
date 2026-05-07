package com.chapkir.filetask.repository

import com.chapkir.filetask.entity.TaskEventEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TaskEventRepository : JpaRepository<TaskEventEntity, Long> {
    fun findByTaskIdOrderByCreatedAtAsc(taskId: UUID): List<TaskEventEntity>
}