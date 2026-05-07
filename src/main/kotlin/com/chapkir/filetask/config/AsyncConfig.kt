package com.chapkir.filetask.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.Executor

@EnableAsync
@Configuration
class AsyncConfig(
    @Value("\${app.task.max-parallel-tasks:2}")
    private val maxParallelTasks: Int
) {
    @Bean("taskExecutor")
    fun taskExecutor(): Executor {
        val executor = ThreadPoolTaskExecutor()

        executor.corePoolSize = maxParallelTasks
        executor.maxPoolSize = maxParallelTasks
        executor.queueCapacity = 100
        executor.setThreadNamePrefix("task-processor-")
        executor.initialize()

        return executor
    }
}