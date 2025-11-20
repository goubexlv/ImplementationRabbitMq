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
            exchange = "user.new"
            type = "fanout"
            durable = true
        }

        queues.forEach { q ->
            queueBind {
                queue = q
                exchange = "user.new"

                queueDeclare {
                    queue = q
                    durable = true
                    arguments = mapOf(
                        "x-message-ttl" to 60000,         // TTL = 60s (en ms)
                        "x-max-length" to 10000,          // max 10k messages
                        "x-max-length-bytes" to 5_000_000 // 5 MB max (optionnel)
                    )
                }
            }
        }
    }

    
    routing {
//        rabbitmq {
//            get("/rabbitmq") {
//                basicPublish {
//                    exchange = "test-exchange"
//                    routingKey = "test-routing-key"
//                    properties = basicProperties {
//                        correlationId = "jetbrains"
//                        type = "plugin"
//                        headers = mapOf("ktor" to "rabbitmq")
//                    }
//                    message { "Hello Ktor!" }
//                }
//
//                call.respondText("Hello RabbitMQ!")
//            }
//        }
//
//        rabbitmq {
//            basicConsume {
//                autoAck = true
//                queue = "test-queue"
//                dispatcher = Dispatchers.rabbitMQ
//                coroutinePollSize = 100
//
//                // If an exception is not properly handled in your business logic,
//                // it will be caught by the default Ktor coroutine scope.
//                // By defining your own coroutine scope, you gain more flexibility in handling exceptions.
//                deliverCallback<String> { message ->
//                    log.info("Received message: $message")
//                    error("Error during message processing: $message")
//                }
//
//                // Define a callback to handle deserialization failures.
//                // For example, you could redirect such messages to a dead-letter queue.
//                deliverFailureCallback { message ->
//                    log.info("Received undeliverable message (deserialization failed): ${message.body.toString(Charsets.UTF_8)}")
//                }
//            }
//        }
    }
}
