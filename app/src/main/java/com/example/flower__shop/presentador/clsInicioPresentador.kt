package com.example.flower__shop.presentador

import com.example.flower__shop.modelo.clsCarritoModelo
import com.example.flower__shop.modelo.clsInicioModelo
import com.example.flower__shop.modelo.dataProductoItem
import com.example.flower__shop.vista.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsInicioPresentador(
    private val vista: MainActivity,
    private val idCliente: Int = 0
) {

    private val modeloInicio = clsInicioModelo()
    private val modeloCarrito = clsCarritoModelo()

    fun iniciar() {
        cargarOcasiones()
        cargarProductosDestacados()
    }

    fun cargarOcasiones() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val ocasiones = modeloInicio.obtenerOcasiones()
                vista.mostrarOcasiones(ocasiones)
            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar ocasiones: " + e.localizedMessage
                )
            }
        }
    }

    fun cargarProductosDestacados() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val productos = modeloInicio.obtenerProductosDestacados()
                vista.mostrarProductosDestacados(productos)
            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar productos destacados: " + e.localizedMessage
                )
            }
        }
    }

    fun agregarProductoAlCarrito(producto: dataProductoItem, cantidad: Int = 1) {
        if (idCliente <= 0) {
            vista.mostrarError("Inicia sesión para agregar productos al carrito")
            return
        }

        if (!producto.disponible) {
            vista.mostrarError("Producto sin disponibilidad")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modeloCarrito.agregarAlCarrito(
                    idCliente = idCliente,
                    idProducto = producto.idProducto,
                    cantidad = cantidad
                )
                if (respuesta.exito) {
                    vista.mostrarMensaje(respuesta.mensaje)
                } else {
                    vista.mostrarError(respuesta.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al agregar al carrito: " + e.localizedMessage)
            }
        }
    }
}