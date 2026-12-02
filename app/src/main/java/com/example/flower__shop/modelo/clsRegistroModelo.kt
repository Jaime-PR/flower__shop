package com.example.flower__shop.modelo

import com.example.flower__shop.red.RetroFitCliente
import org.json.JSONObject

class clsRegistroModelo {

    suspend fun registrarCliente(
        nombre: String,
        apellidoPaterno: String,
        apellidoMaterno: String,
        correo: String,
        telefono: String,
        password: String
    ): Result<dataRegistroResponse> {
        return try {
            val request = dataRegistroRequest(
                nombre = nombre,
                apellidoPaterno = apellidoPaterno,
                apellidoMaterno = apellidoMaterno,
                correo = correo,
                telefono = telefono,
                password = password
            )
            val response = RetroFitCliente.apiService.registrarCliente(request)

            if (response.isSuccessful && response.body() != null) {
                val datos = response.body()!!
                if (datos.exito) {
                    Result.success(datos)
                } else {
                    Result.failure(Exception(datos.mensaje.ifEmpty { "No se pudo crear la cuenta." }))
                }
            } else {
                val errorString = try { response.errorBody()?.string() } catch (_: Exception) { null }
                var mensajeServidor = ""

                if (!errorString.isNullOrBlank()) {
                    try {
                        val jsonObj = JSONObject(errorString)
                        mensajeServidor = jsonObj.optString("mensaje", jsonObj.optString("error", ""))
                    } catch (_: Exception) { }
                }

                val mensajeError = if (mensajeServidor.isNotBlank()) {
                    mensajeServidor
                } else {
                    "Error en el servidor (${response.code()})."
                }

                Result.failure(Exception(mensajeError))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: verifica tu internet."))
        }
    }
}
