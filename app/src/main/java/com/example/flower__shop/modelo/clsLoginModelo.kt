package com.example.flower__shop.modelo

import com.example.flower__shop.red.RetroFitCliente
import retrofit2.Response

class clsLoginModelo {

    suspend fun iniciarSesion(correo: String, password: String): Response<dataLoginResponse> {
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
            return responseBase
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
                return responseRep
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
                return responseEmp
            }
        } catch (_: Exception) { }

        try {
            val responseEmpleadoEndpoint = RetroFitCliente.apiService.loginEmpleado(requestBase)
            if (responseEmpleadoEndpoint.isSuccessful && responseEmpleadoEndpoint.body()?.exito == true) {
                return responseEmpleadoEndpoint
            }
        } catch (_: Exception) { }

        try {
            val responseRepartidorEndpoint = RetroFitCliente.apiService.loginRepartidor(requestBase)
            if (responseRepartidorEndpoint.isSuccessful && responseRepartidorEndpoint.body()?.exito == true) {
                return responseRepartidorEndpoint
            }
        } catch (_: Exception) { }

        return responseBase ?: RetroFitCliente.apiService.login(requestBase)
    }
}