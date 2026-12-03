package com.example.flower__shop.vista

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.flower__shop.R
import com.example.flower__shop.adaptador.OcasionAdapter
import com.example.flower__shop.adaptador.ProductoDestacadoAdapter
import com.example.flower__shop.modelo.dataMotivo
import com.example.flower__shop.modelo.dataProductoItem
import com.example.flower__shop.presentador.clsInicioPresentador

class MainActivity : AppCompatActivity() {

    private lateinit var presentador: clsInicioPresentador

    private lateinit var btnBuscar: ImageButton
    private lateinit var btnCarrito: ImageButton

    private lateinit var rvOcasiones: RecyclerView
    private lateinit var rvProductosDestacados: RecyclerView

    private lateinit var ocasionAdapter: OcasionAdapter
    private lateinit var productoDestacadoAdapter: ProductoDestacadoAdapter

    private lateinit var navExplorar: LinearLayout
    private lateinit var navCarrito: LinearLayout
    private lateinit var navPerfil: LinearLayout

    private var idClienteActual: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        idClienteActual = obtenerIdCliente()

        btnBuscar = findViewById(R.id.btnBuscar)
        btnCarrito = findViewById(R.id.btnCarrito)

        rvOcasiones = findViewById(R.id.rvOcasiones)
        rvProductosDestacados = findViewById(R.id.rvProductosDestacados)

        navExplorar = findViewById(R.id.navExplorar)
        navCarrito = findViewById(R.id.navCarrito)
        navPerfil = findViewById(R.id.navPerfil)

        presentador = clsInicioPresentador(this, idClienteActual)

        configurarRecyclerViews()
        configurarEventos()

        presentador.iniciar()
    }

    override fun onResume() {
        super.onResume()
        val nuevoId = obtenerIdCliente()
        if (nuevoId != idClienteActual) {
            idClienteActual = nuevoId
            presentador = clsInicioPresentador(this, idClienteActual)
        }
    }

    private fun obtenerIdCliente(): Int {
        val prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE)
        val sesionActiva = prefs.getBoolean("sesion_activa", false)
        val tipoUsuario = prefs.getString("tipo_usuario", "")

        if (sesionActiva && tipoUsuario == "cliente") {
            val idPrefs = prefs.getInt("id_cliente", 0)
            if (idPrefs > 0) return idPrefs
        }
        return 0
    }

    private fun configurarRecyclerViews() {
        ocasionAdapter = OcasionAdapter(
            activity = this,
            listaOcasiones = emptyList(),
            onOcasionClick = { ocasion ->
                val intent = Intent(this, pantalla_explorar::class.java)
                intent.putExtra("id_motivo", ocasion.idMotivo)
                startActivity(intent)
            }
        )

        rvOcasiones.layoutManager = GridLayoutManager(this, 2)
        rvOcasiones.adapter = ocasionAdapter

        productoDestacadoAdapter = ProductoDestacadoAdapter(
            activity = this,
            listaProductos = emptyList(),
            onProductoClick = { producto ->
                val intent = Intent(this, pantalla_detalle_producto::class.java)
                intent.putExtra("id_producto", producto.idProducto)
                intent.putExtra("id_cliente", idClienteActual)
                startActivity(intent)
            },
            onAgregarCarritoClick = { producto ->
                presentador.agregarProductoAlCarrito(producto, 1)
            }
        )

        rvProductosDestacados.layoutManager = LinearLayoutManager(this)
        rvProductosDestacados.adapter = productoDestacadoAdapter
    }

    private fun obtenerIdCliente(): Int {
        val prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE)
        val prefsApp = getSharedPreferences("ConfigApp", MODE_PRIVATE)

        val sesionActiva = prefs.getBoolean("sesion_activa", false)
        val esInvitado = prefsApp.getBoolean("modo_invitado", false)
        val tipoUsuario = prefs.getString("tipo_usuario", "")

        if (sesionActiva && !esInvitado && tipoUsuario == "cliente") {
            val idPrefs = prefs.getInt("id_cliente", 0)
            if (idPrefs > 0) return idPrefs
        }
        return 0
    }

    fun irAIniciarSesion() {
        val intentLogin = Intent(this, iniciar_sesion_cliente::class.java)
        intentLogin.putExtra("volver_atras", true)
        startActivity(intentLogin)
    }

    fun irAExplorar(idMotivo: Int = 0) {
        val intent = Intent(this, pantalla_explorar::class.java)
        if (idMotivo > 0) {
            intent.putExtra("id_motivo", idMotivo)
        }
        startActivity(intent)
    }

    fun irACarrito() {
        val intent = Intent(this, pantalla_carrito::class.java)
        startActivity(intent)
    }

    fun abrirDetalleProducto(idProducto: Int, idCliente: Int) {
        val intent = Intent(this, pantalla_detalle_producto::class.java)
        intent.putExtra("id_producto", idProducto)
        intent.putExtra("id_cliente", idCliente)
        startActivity(intent)
    }

    private fun configurarEventos() {
        btnBuscar.setOnClickListener {
            val intent = Intent(this, pantalla_explorar::class.java)
            intent.putExtra("enfocar_buscador", true)
            startActivity(intent)
        }

        btnCarrito.setOnClickListener {
            startActivity(Intent(this, pantalla_carrito::class.java))
        }

        navExplorar.setOnClickListener {
            startActivity(Intent(this, pantalla_explorar::class.java))
        }

        navCarrito.setOnClickListener {
            startActivity(Intent(this, pantalla_carrito::class.java))
        }

        navPerfil.setOnClickListener {
            startActivity(Intent(this, pantalla_perfil::class.java))
        }
    }

    fun mostrarOcasiones(ocasiones: List<dataMotivo>) {
        ocasionAdapter.actualizarLista(ocasiones)
    }

    fun mostrarProductosDestacados(productos: List<dataProductoItem>) {
        productoDestacadoAdapter.actualizarLista(productos)
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}