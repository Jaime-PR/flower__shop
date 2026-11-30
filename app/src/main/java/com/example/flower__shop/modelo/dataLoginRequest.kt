package com.example.flower__shop.modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataLoginRequest(
    @SerialName("correo") val correo: String = "",
    @SerialName("password") val password: String = "",
    @SerialName("tipo_usuario") val tipoUsuario: String? = null,
    @SerialName("tipo") val tipo: String? = null,
    @SerialName("rol") val rol: String? = null
)
