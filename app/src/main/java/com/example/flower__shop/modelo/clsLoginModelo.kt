package com.example.flower__shop.modelo

import com.example.flower__shop.red.RetroFitCliente
import org.json.JSONObject

class clsLoginModelo {

    suspend fun iniciarSesion(correo: String, password: String): Result<dataLoginResponse> {
        return try {
            val requestBase = dataLoginRequest(
                correo = correo,
                password = password
            )

            val responseBase = try {
                RetroFitCliente.apiService.login(requestBase)
            } catch (_: Exception) {
                null
            }

            if (responseBase != null && responseBase.isSuccessful && responseBase.body()?.exito == true) {
                return Result.success(responseBase.body()!!)
            }

            val requestRepartidor = dataLoginRequest(
                correo = correo,
                password = password,
                tipoUsuario = "repartidor",
                tipo = "repartidor",
                rol = "repartidor"
            )
            try {
                val responseRep = RetroFitCliente.apiService.login(requestRepartidor)
                if (responseRep.isSuccessful && responseRep.body()?.exito == true) {
                    return Result.success(responseRep.body()!!)
                }
            } catch (_: Exception) { }

            val requestEmpleado = dataLoginRequest(
                correo = correo,
                password = password,
                tipoUsuario = "empleado",
                tipo = "empleado",
                rol = "empleado"
            )
            try {
                val responseEmp = RetroFitCliente.apiService.login(requestEmpleado)
                if (responseEmp.isSuccessful && responseEmp.body()?.exito == true) {
                    return Result.success(responseEmp.body()!!)
                }
            } catch (_: Exception) { }

            try {
                val responseEmpleadoEndpoint = RetroFitCliente.apiService.loginEmpleado(requestBase)
                if (responseEmpleadoEndpoint.isSuccessful && responseEmpleadoEndpoint.body()?.exito == true) {
                    return Result.success(responseEmpleadoEndpoint.body()!!)
                }
            } catch (_: Exception) { }

            try {
                val responseRepartidorEndpoint = RetroFitCliente.apiService.loginRepartidor(requestBase)
                if (responseRepartidorEndpoint.isSuccessful && responseRepartidorEndpoint.body()?.exito == true) {
                    return Result.success(responseRepartidorEndpoint.body()!!)
                }
            } catch (_: Exception) { }

            val finalResp = responseBase ?: RetroFitCliente.apiService.login(requestBase)
            if (finalResp.isSuccessful && finalResp.body() != null) {
                val datos = finalResp.body()!!
                if (datos.exito) {
                    Result.success(datos)
                } else {
                    Result.failure(Exception(datos.mensaje.ifEmpty { "Correo o contraseña incorrectos." }))
                }
            } else {
                val errorString = try { finalResp.errorBody()?.string() } catch (_: Exception) { null }
                var mensajeServidor = ""

                if (!errorString.isNullOrBlank()) {
                    try {
                        val jsonObj = JSONObject(errorString)
                        mensajeServidor = jsonObj.optString("mensaje", jsonObj.optString("error", ""))
                    } catch (_: Exception) { }
                }

                val mensajeError = when {
                    mensajeServidor.isNotBlank() -> mensajeServidor
                    finalResp.code() == 404 -> "Usuario no encontrado o credenciales incorrectas. Verifica tu correo y contraseña."
                    finalResp.code() == 401 -> "Credenciales no válidas. Revisa tu correo y contraseña."
                    else -> "Error en el servidor (${finalResp.code()})."
                }

                Result.failure(Exception(mensajeError))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al iniciar sesión: ${e.localizedMessage ?: e.message ?: "verifica tu conexión"}"))
        }
    }
}
