package com.example.agenda20.contacto

import java.io.Serializable

// Clase que define la estructura del objeto contacto
data class Contacto(
    val id: String = "",
    val nombre: String,
    val telefono: String,
    val email: String? = null,
    val categoria: String = "Otros",
    val favorito: Boolean = false,
    val notas: String? = null
) : Serializable
