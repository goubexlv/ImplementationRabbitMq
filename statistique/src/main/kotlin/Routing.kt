package com.example

import com.example.data.Compte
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
import kotlinx.serialization.json.Json
import org.slf4j.event.*

fun Application.configureRouting() {
    routing {

        val queues = listOf(
            "user.save",
            "user.sta"
        )

        rabbitmq {
            queues.forEach { q ->
                basicConsume {
                    autoAck = true
                    queue = q
                    dispatcher = Dispatchers.rabbitMQ
                    coroutinePollSize = 100

                    deliverCallback<String> { _, message ->

                        val receive = Json.decodeFromString<Compte>(message)
                        log.info("Queue = $q")
                        log.info("nom: ${receive.nom}")
                        log.info("prenom: ${receive.prenom}")
                        log.info("email: ${receive.email}")
                        log.info("job: ${receive.job}")
                        //error("Error during message processing: $message")
                    }

                }
            }

        }
    }
}
