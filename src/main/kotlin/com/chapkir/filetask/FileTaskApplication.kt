package com.chapkir.filetask


import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@SpringBootApplication
class FileTaskApplication

fun main(args: Array<String>) {
    runApplication<FileTaskApplication>(*args)
}