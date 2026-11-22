package com.example.bitepos.data.model

data class Negocio(
    val id: String = "",
    val nombre: String = "",
    val adminEmail: String = "",
    val cocinaPin: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)

data class UserSession(
    val userId: String = "",
    val negocioId: String = "",
    val nombreNegocio: String = "",
    val email: String = "",
    val rol: Rol = Rol.ADMIN
)
