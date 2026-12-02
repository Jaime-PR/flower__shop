package com.example.flower__shop.vista

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.flower__shop.R
import com.example.flower__shop.adaptador.PedidoRepartidorAdapter
import com.example.flower__shop.modelo.PedidoRepartidor
import com.example.flower__shop.presentador.RepartidorPresenter

class pantalla_repartidor : AppCompatActivity() {

    private lateinit var txtNombreRepartidor: TextView
    private lateinit var txtContadorPendientes: TextView
    private lateinit var btnActualizarEntregas: ImageButton
    private lateinit var rvPedidosRepartidor: RecyclerView
    private lateinit var layoutSinPedidos: LinearLayout
    private lateinit var navInicio: LinearLayout
    private lateinit var navPerfil: LinearLayout

    private lateinit var adaptador: PedidoRepartidorAdapter
    private lateinit var presenter: RepartidorPresenter
    private val listaPedidosActivos = mutableListOf<PedidoRepartidor>()
    private var idEmpleado: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_repartidor)

        presenter = RepartidorPresenter(this)

        enlazarVistas()
        cargarDatosSesion()
        configurarRecyclerView()
        configurarEventos()

        presenter.cargarPedidos(idEmpleado)
    }

    private fun enlazarVistas() {
        txtNombreRepartidor = findViewById(R.id.txtNombreRepartidor)
        txtContadorPendientes = findViewById(R.id.txtContadorPendientes)
        btnActualizarEntregas = findViewById(R.id.btnActualizarEntregas)
        rvPedidosRepartidor = findViewById(R.id.rvPedidosRepartidor)
        layoutSinPedidos = findViewById(R.id.layoutSinPedidos)
        navInicio = findViewById(R.id.navInicio)
        navPerfil = findViewById(R.id.navPerfil)
    }

    private fun cargarDatosSesion() {
        val prefs = getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
        idEmpleado = prefs.getInt("id_empleado", 0)
        val nombreCompleto = prefs.getString("nombre", "")?.trim() ?: ""
        val primerNombre = nombreCompleto.split(" ").firstOrNull()?.takeIf { it.isNotEmpty() } ?: "Repartidor"
        txtNombreRepartidor.text = "Hola, $primerNombre"
    }

    private fun configurarRecyclerView() {
        rvPedidosRepartidor.layoutManager = LinearLayoutManager(this)
        adaptador = PedidoRepartidorAdapter(listaPedidosActivos) { pedido, posicion ->
            confirmarEntregaDialogo(pedido, posicion)
        }
        rvPedidosRepartidor.adapter = adaptador
    }

    private fun configurarEventos() {
        btnActualizarEntregas.setOnClickListener {
            mostrarMensaje("Actualizando pedidos...")
            presenter.cargarPedidos(idEmpleado)
        }

        navInicio.setOnClickListener {
            presenter.cargarPedidos(idEmpleado)
        }

        navPerfil.setOnClickListener {
            startActivity(Intent(this, pantalla_perfil_empleado::class.java))
        }
    }

    private fun confirmarEntregaDialogo(pedido: PedidoRepartidor, posicion: Int) {
        AlertDialog.Builder(this)
            .setTitle("Finalizar entrega")
            .setMessage("¿Confirmar la entrega del Pedido #${pedido.idPedido}?\n\n • Cliente: ${pedido.nombreCliente}\n • Dirección: ${pedido.direccion}")
            .setPositiveButton("Entregado") { _, _ ->
                presenter.marcarComoEntregado(pedido, posicion)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun mostrarPedidos(pedidos: List<PedidoRepartidor>) {
        listaPedidosActivos.clear()
        listaPedidosActivos.addAll(pedidos)
        adaptador.notifyDataSetChanged()
    }

    fun eliminarPedidoDeLista(posicion: Int) {
        if (posicion in listaPedidosActivos.indices) {
            listaPedidosActivos.removeAt(posicion)
            adaptador.notifyItemRemoved(posicion)
            actualizarContador(listaPedidosActivos.size)
        }
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    fun actualizarContador(total: Int) {
        txtContadorPendientes.text = total.toString()
        if (total == 0) {
            rvPedidosRepartidor.visibility = View.GONE
            layoutSinPedidos.visibility = View.VISIBLE
        } else {
            rvPedidosRepartidor.visibility = View.VISIBLE
            layoutSinPedidos.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        presenter.destruir()
        super.onDestroy()
    }
}