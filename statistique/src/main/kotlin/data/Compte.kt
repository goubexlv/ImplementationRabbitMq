package com.example.data

import kotlinx.serialization.Serializable

@Serializable
data class Compte(
    val nom : String,
    val prenom : String,
    val email : String,
    val job : String
)
