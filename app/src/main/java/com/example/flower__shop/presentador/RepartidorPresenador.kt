package com.example.flower__shop.presentador

import com.example.flower__shop.modelo.PedidoRepartidor
import com.example.flower__shop.modelo.clsRepartidorModelo
import com.example.flower__shop.vista.pantalla_repartidor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RepartidorPresenter(
    private var view: pantalla_repartidor?,
    private val modelo: clsRepartidorModelo = clsRepartidorModelo()
) {

    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    fun cargarPedidos(idEmpleado: Int) {
        scope.launch {
            val resultado = modelo.obtenerPedidos(idEmpleado)
            withContext(Dispatchers.Main) {
                resultado.onSuccess { lista ->
                    view?.mostrarPedidos(lista)
                    view?.actualizarContador(lista.size)
                }.onFailure { error ->
                    view?.mostrarMensaje("Error: ${error.message}")
                }
            }
        }
    }

    fun marcarComoEntregado(pedido: PedidoRepartidor, posicion: Int) {
        scope.launch {
            val resultado = modelo.marcarPedidoEntregado(pedido.idPedido)
            withContext(Dispatchers.Main) {
                resultado.onSuccess {
                    view?.eliminarPedidoDeLista(posicion)
                    view?.mostrarMensaje("Pedido #${pedido.idPedido} entregado")
                }.onFailure { error ->
                    view?.mostrarMensaje("Error: ${error.message}")
                }
            }
        }
    }

    fun destruir() {
        job.cancel()
        view = null
    }

    fun onDestroy() {
        destruir()
    }
}
