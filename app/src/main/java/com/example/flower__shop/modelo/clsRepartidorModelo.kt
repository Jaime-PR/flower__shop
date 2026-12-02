package com.example.flower__shop.modelo

import com.example.flower__shop.red.RetroFitCliente
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class PedidoRepartidor(
    val idPedido: Int,
    val nombreCliente: String,
    val direccion: String,
    val telefono: String,
    val estado: String
)

class clsRepartidorModelo {

    suspend fun obtenerPedidos(idEmpleado: Int): Result<List<PedidoRepartidor>> {
        return try {
            val response = RetroFitCliente.apiService.obtenerPedidosRepartidor(idEmpleado)
            if (response.isSuccessful && response.body() != null) {
                val rawJson = response.body()!!.string().trim()
                val jsonArray = if (rawJson.startsWith("[")) {
                    JSONArray(rawJson)
                } else {
                    val root = JSONObject(rawJson)
                    root.optJSONArray("pedidos") ?: root.optJSONArray("data") ?: JSONArray()
                }

                val lista = mutableListOf<PedidoRepartidor>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    lista.add(
                        PedidoRepartidor(
                            idPedido = obj.optInt("id_Envio", obj.optInt("id_pedido", 0)),
                            nombreCliente = obj.optString("nombre_cliente", obj.optString("cliente", "Cliente")),
                            direccion = obj.optString("direccion", "Sin dirección"),
                            telefono = obj.optString("telefono", ""),
                            estado = obj.optString("estado", "Pendiente")
                        )
                    )
                }
                Result.success(lista)
            } else {
                Result.failure(Exception("Error del servidor: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun marcarPedidoEntregado(idPedido: Int): Result<Boolean> {
        return try {
            val jsonBody = JSONObject().apply {
                put("id_Envio", idPedido)
                put("id_pedido", idPedido)
                put("estado", "Entregado")
            }.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

            val response = RetroFitCliente.apiService.actualizarEstadoPedido(jsonBody)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("No se pudo actualizar (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}