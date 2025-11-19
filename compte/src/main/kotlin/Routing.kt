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
        get("/compte") {
            call.respondText("Hello World!")
        }

        post("/compte") {
            val compte = call.receive<Compte>()
            val send = Json.encodeToString(compte)

            // direct send
            rabbitmq {
                basicPublish {
                    exchange = "user.new.notification"
                    routingKey = "user.new.notification"
                    message { compte }
                }
            }

            // direct send
            rabbitmq {
                basicPublish {
                    exchange = "user.new.sta"
                    routingKey = "user.new.sta"
                    message { compte }
                }
            }

        }
    }
}
