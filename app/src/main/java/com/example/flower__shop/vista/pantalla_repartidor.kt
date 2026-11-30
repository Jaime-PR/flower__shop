package com.example.flower__shop.vista

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.flower__shop.R
import com.example.flower__shop.red.RetroFitCliente
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class pantalla_repartidor : AppCompatActivity() {

    private lateinit var txtNombreRepartidor: TextView
    private lateinit var txtContadorPendientes: TextView
    private lateinit var txtContadorEntregados: TextView
    private lateinit var btnActualizarEntregas: ImageButton
    private lateinit var rvPedidosRepartidor: RecyclerView
    private lateinit var layoutSinPedidos: LinearLayout

    private lateinit var navInicio: LinearLayout
    private lateinit var navPerfil: LinearLayout

    private lateinit var adaptador: PedidoAdapter
    private val listaPedidosActivos = mutableListOf<PedidoItem>()

    private var idEmpleado: Int = 0
    private var totalEntregadosHoy: Int = 0

    data class PedidoItem(
        val idPedido: Int,
        val nombreCliente: String,
        val direccion: String,
        val telefono: String,
        val estado: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_repartidor)

        enlazarVistas()
        cargarDatosSesion()
        configurarRecyclerView()
        configurarEventos()
        cargarPedidosDesdeApi()
    }

    override fun onResume() {
        super.onResume()
        cargarPedidosDesdeApi()
    }

    private fun enlazarVistas() {
        txtNombreRepartidor = findViewById(R.id.txtNombreRepartidor)
        txtContadorPendientes = findViewById(R.id.txtContadorPendientes)
        txtContadorEntregados = findViewById(R.id.txtContadorEntregados)
        btnActualizarEntregas = findViewById(R.id.btnActualizarEntregas)
        rvPedidosRepartidor = findViewById(R.id.rvPedidosRepartidor)
        layoutSinPedidos = findViewById(R.id.layoutSinPedidos)

        navInicio = findViewById(R.id.navInicio)
        navPerfil = findViewById(R.id.navPerfil)
    }

    private fun cargarDatosSesion() {
        val prefs = getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
        idEmpleado = prefs.getInt("id_empleado", 0)
        if (idEmpleado <= 0) {
            idEmpleado = 1
        }
        totalEntregadosHoy = prefs.getInt("entregados_hoy_$idEmpleado", 0)
        val nombreCompleto = prefs.getString("nombre", "")?.trim() ?: ""

        val primerNombre = nombreCompleto.split(" ").firstOrNull()?.takeIf { it.isNotEmpty() } ?: "Repartidor"
        txtNombreRepartidor.text = "Hola, $primerNombre"
    }

    private fun configurarRecyclerView() {
        rvPedidosRepartidor.layoutManager = LinearLayoutManager(this)
        adaptador = PedidoAdapter(listaPedidosActivos) { pedido, posicion ->
            confirmarEntregaDialogo(pedido, posicion)
        }
        rvPedidosRepartidor.adapter = adaptador
    }

    private fun configurarEventos() {
        btnActualizarEntregas.setOnClickListener {
            Toast.makeText(this, "Actualizando pedidos...", Toast.LENGTH_SHORT).show()
            cargarPedidosDesdeApi()
        }

        navInicio.setOnClickListener {
            cargarPedidosDesdeApi()
        }

        navPerfil.setOnClickListener {
            startActivity(Intent(this, pantalla_perfil_empleado::class.java))
        }
    }

    private fun cargarPedidosDesdeApi() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetroFitCliente.apiService.obtenerPedidosRepartidor(idEmpleado)

                if (response.isSuccessful && response.body() != null) {
                    val rawJson = response.body()!!.string().trim()

                    val jsonArray = if (rawJson.startsWith("[")) {
                        JSONArray(rawJson)
                    } else {
                        val root = JSONObject(rawJson)
                        root.optJSONArray("pedidos")
                            ?: root.optJSONArray("data")
                            ?: JSONArray()
                    }

                    val pendientesTemp = mutableListOf<PedidoItem>()
                    var entregadosCount = 0

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val estado = obj.optString("estado", "En camino")

                        if (estado.equals("entregado", ignoreCase = true)) {
                            entregadosCount++
                        } else {
                            pendientesTemp.add(
                                PedidoItem(
                                    idPedido = obj.optInt("id_Envio", obj.optInt("id_pedido", 0)),
                                    nombreCliente = obj.optString("nombre_cliente", obj.optString("cliente", "Cliente")),
                                    direccion = obj.optString("direccion", "Sin dirección"),
                                    telefono = obj.optString("telefono", ""),
                                    estado = estado
                                )
                            )
                        }
                    }

                    pendientesTemp.sortBy { it.idPedido }

                    withContext(Dispatchers.Main) {
                        listaPedidosActivos.clear()
                        listaPedidosActivos.addAll(pendientesTemp)
                        if (entregadosCount > totalEntregadosHoy) {
                            totalEntregadosHoy = entregadosCount
                        }
                        adaptador.notifyDataSetChanged()
                        actualizarContadores()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        actualizarContadores()
                        Toast.makeText(this@pantalla_repartidor, "Error del servidor: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    actualizarContadores()
                    Toast.makeText(this@pantalla_repartidor, "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun confirmarEntregaDialogo(pedido: PedidoItem, posicion: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Finalizar entrega")
            .setMessage("¿Confirmas la entrega del Pedido #${pedido.idPedido}?\n\n• Cliente: ${pedido.nombreCliente}\n• Dirección: ${pedido.direccion}")
            .setPositiveButton("Entregado") { _, _ ->
                marcarPedidoEntregadoEnApi(pedido, posicion)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun marcarPedidoEntregadoEnApi(pedido: PedidoItem, posicion: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val jsonBody = JSONObject().apply {
                    put("id_Envio", pedido.idPedido)
                    put("id_pedido", pedido.idPedido)
                    put("estado", "Entregado")
                }.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

                val response = RetroFitCliente.apiService.actualizarEstadoPedido(jsonBody)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        if (posicion in listaPedidosActivos.indices) {
                            listaPedidosActivos.removeAt(posicion)
                            adaptador.notifyItemRemoved(posicion)
                        }
                        totalEntregadosHoy++
                        val prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE)
                        prefs.edit().putInt("entregados_hoy_$idEmpleado", totalEntregadosHoy).apply()
                        actualizarContadores()
                        Toast.makeText(this@pantalla_repartidor, "Pedido #${pedido.idPedido} entregado", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@pantalla_repartidor, "No se pudo actualizar (${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@pantalla_repartidor, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun actualizarContadores() {
        val pendientes = listaPedidosActivos.size
        txtContadorPendientes.text = pendientes.toString()
        txtContadorEntregados.text = totalEntregadosHoy.toString()

        val prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE)
        prefs.edit().putInt("entregados_hoy_$idEmpleado", totalEntregadosHoy).apply()

        if (pendientes == 0) {
            rvPedidosRepartidor.visibility = View.GONE
            layoutSinPedidos.visibility = View.VISIBLE
        } else {
            rvPedidosRepartidor.visibility = View.VISIBLE
            layoutSinPedidos.visibility = View.GONE
        }
    }

    inner class PedidoAdapter(
        private val items: List<PedidoItem>,
        private val onConfirmarClick: (PedidoItem, Int) -> Unit
    ) : RecyclerView.Adapter<PedidoAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val idPedido: TextView = view.findViewById(R.id.id_pedido)
            val txtEstadoPedido: TextView = view.findViewById(R.id.txtEstadoPedido)
            val txtClientePedido: TextView = view.findViewById(R.id.txtClientePedido)
            val txtDireccionPedido: TextView = view.findViewById(R.id.txtDireccionPedido)
            val btnLlamarCliente: MaterialButton = view.findViewById(R.id.btnLlamarCliente)
            val btnMarcarEntregado: MaterialButton = view.findViewById(R.id.btnMarcarEntregado)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val vista = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_pedido_repartidor, parent, false)
            return ViewHolder(vista)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val pedido = items[position]

            holder.idPedido.text = "Pedido #${pedido.idPedido}"
            holder.txtEstadoPedido.text = pedido.estado
            holder.txtClientePedido.text = pedido.nombreCliente
            holder.txtDireccionPedido.text = pedido.direccion

            holder.btnLlamarCliente.setOnClickListener {
                if (pedido.telefono.isNotBlank()) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${pedido.telefono}"))
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@pantalla_repartidor, "Sin teléfono registrado", Toast.LENGTH_SHORT).show()
                }
            }

            holder.btnMarcarEntregado.setOnClickListener {
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onConfirmarClick(pedido, pos)
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}