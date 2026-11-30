package com.example.flower__shop.vista

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flower__shop.R
import com.example.flower__shop.presentador.clsPerfilEmpleadoPresentador
import com.google.android.material.button.MaterialButton

class pantalla_perfil_empleado : AppCompatActivity() {

    private lateinit var presentador: clsPerfilEmpleadoPresentador

    private lateinit var txtNombreUsuario: TextView
    private lateinit var txtCorreo: TextView
    private lateinit var txtTelefono: TextView
    private lateinit var btnCerrarSesion: MaterialButton

    private lateinit var navPedidos: LinearLayout
    private lateinit var navPerfil: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pantalla_perfil_empleado)

        txtNombreUsuario = findViewById(R.id.txtNombreUsuario)
        txtCorreo = findViewById(R.id.txtCorreo)
        txtTelefono = findViewById(R.id.txtTelefono)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)

        navPedidos = findViewById(R.id.navPedidos)
        navPerfil = findViewById(R.id.navPerfil)

        val prefs = getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
        val idEmpleado = intent.getIntExtra("id_empleado", prefs.getInt("id_empleado", 0))

        val nombreLocal = prefs.getString("nombre", "") ?: ""
        val correoLocal = prefs.getString("correo", "") ?: ""
        val telefonoLocal = prefs.getString("telefono", "") ?: ""

        if (nombreLocal.isNotBlank() || correoLocal.isNotBlank()) {
            mostrarPerfil(
                nombreCompleto = nombreLocal.ifEmpty { "Repartidor" },
                correo = correoLocal,
                telefono = telefonoLocal.ifEmpty { "Sin teléfono registrado" }
            )
        }

        if (idEmpleado > 0) {
            presentador = clsPerfilEmpleadoPresentador(this, idEmpleado)
            presentador.iniciar()
        }

        configurarEventos()
    }

    private fun configurarEventos() {
        btnCerrarSesion.setOnClickListener {
            val prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE)
            val idEmp = prefs.getInt("id_empleado", 0)
            val entregadosPrevios = prefs.getInt("entregados_hoy_$idEmp", 0)

            prefs.edit().apply {
                clear()
                putInt("entregados_hoy_$idEmp", entregadosPrevios)
                apply()
            }

            getSharedPreferences("ConfigApp", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("modo_invitado", false)
                .apply()

            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

            val intentLogin = Intent(this, iniciar_sesion_cliente::class.java)
            intentLogin.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intentLogin)
            finish()
        }

        navPedidos.setOnClickListener {
            val intentPedidos = Intent(this, pantalla_repartidor::class.java)
            intentPedidos.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intentPedidos)
            finish()
        }
    }

    fun mostrarPerfil(nombreCompleto: String, correo: String, telefono: String) {
        txtNombreUsuario.text = nombreCompleto
        txtCorreo.text = correo
        txtTelefono.text = telefono
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}