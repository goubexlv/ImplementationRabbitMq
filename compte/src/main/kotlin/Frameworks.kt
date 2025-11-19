package com.example

import io.github.damir.denis.tudor.ktor.server.rabbitmq.RabbitMQ
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.*
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.slf4j.event.*

fun Application.configureFrameworks() {
    val exceptionHandler = CoroutineExceptionHandler { _, throwable -> log.error("ExceptionHandler got $throwable") }
    val rabbitMQScope = CoroutineScope(SupervisorJob() + exceptionHandler)
    
    install(RabbitMQ) {
        uri = "amqp://guest:guest@localhost:5672"
        defaultConnectionName = "default-connection"
        dispatcherThreadPollSize = 4
        tlsEnabled = false
        scope = rabbitMQScope // custom scope, default is the one provided by Ktor
    }

    val queues = listOf(
        "notification.send",
        "user.save",
        "user.sta"
    )


    rabbitmq {
        exchangeDeclare {
            exchange = "user.handle"
            type = "topic"
            durable = true
        }

        queueBind {
            queue = "notification.send"
            exchange = "user.handle"
            routingKey = "notification.user.*"
            queueDeclare {
                queue = "notification.send"
                durable = true
            }
        }

        queueBind {
            queue = "notification.send"
            exchange = "user.handle"
            routingKey = "user.#"
            queueDeclare {
                queue = "notification.send"
                durable = true
            }
        }

        queueBind {
            queue = "user.save"
            exchange = "user.handle"
            routingKey = "user.new.*"
            queueDeclare {
                queue = "user.save"
                durable = true
            }
        }

        queueBind {
            queue = "user.sta"
            exchange = "user.handle"
            routingKey = "user.new.*"
            queueDeclare {
                queue = "user.sta"
                durable = true
            }
        }

    }

    

}
