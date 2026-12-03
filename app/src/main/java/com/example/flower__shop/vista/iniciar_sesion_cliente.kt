package com.example.flower__shop.vista

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flower__shop.R
import com.example.flower__shop.modelo.dataLoginResponse
import com.example.flower__shop.presentador.clsLoginPresentador
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class iniciar_sesion_cliente : AppCompatActivity() {

    private lateinit var presentador: clsLoginPresentador

    private lateinit var etCorreo: TextInputEditText
    private lateinit var etContrasena: TextInputEditText
    private lateinit var btnIniciarSesion: MaterialButton
    private lateinit var btnCrearcuenta: MaterialButton
    private lateinit var btnVolver: TextView
    private lateinit var btnInvitado: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
        val prefsApp = getSharedPreferences("ConfigApp", Context.MODE_PRIVATE)

        val sesionActiva = prefs.getBoolean("sesion_activa", false)
        val esInvitado = prefsApp.getBoolean("modo_invitado", false)
        val volverAtras = intent.getBooleanExtra("volver_atras", false)

        if ((sesionActiva || esInvitado) && !volverAtras) {
            val tipoUsuario = prefs.getString("tipo_usuario", "cliente") ?: "cliente"
            val rol = prefs.getString("rol", "") ?: ""
            val idEmpleado = prefs.getInt("id_empleado", 0)
            val correoGuardado = prefs.getString("correo", "") ?: ""

            val esRepartidor = tipoUsuario.equals("repartidor", ignoreCase = true) ||
                    rol.equals("repartidor", ignoreCase = true) ||
                    tipoUsuario.equals("empleado", ignoreCase = true) ||
                    rol.equals("empleado", ignoreCase = true) ||
                    idEmpleado > 0 ||
                    correoGuardado.contains("repartidor", ignoreCase = true) ||
                    correoGuardado.contains("empleado", ignoreCase = true)

            val destino = if (sesionActiva && esRepartidor) {
                pantalla_repartidor::class.java
            } else {
                MainActivity::class.java
            }
            startActivity(Intent(this, destino))
            finish()
            return
        }

        setContentView(R.layout.activity_iniciar_sesion_cliente)

        presentador = clsLoginPresentador(this)

        enlazarVistas()
        configurarVisibilidadNavegacion()
        configurarEventos()
    }

    private fun enlazarVistas() {
        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        btnCrearcuenta = findViewById(R.id.btnCrearcuenta)
        btnVolver = findViewById(R.id.btnVolver)
        btnInvitado = findViewById(R.id.btnInvitado)
    }

    private fun configurarVisibilidadNavegacion() {
        val volverAtras = intent.getBooleanExtra("volver_atras", false)
        findViewById<View>(R.id.bottomNav)?.visibility = View.GONE
        if (!volverAtras) {
            btnVolver.visibility = View.GONE
        }
    }

    private fun configurarEventos() {
        btnIniciarSesion.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val password = etContrasena.text.toString().trim()
            presentador.validarEIniciarSesion(correo, password)
        }

        btnCrearcuenta.setOnClickListener {
            val intentRegistro = Intent(this, crear_cuenta_cliente::class.java)
            intentRegistro.putExtra("volver_atras", intent.getBooleanExtra("volver_atras", false))
            startActivity(intentRegistro)
            finish()
        }

        btnVolver.setOnClickListener {
            finish()
        }

        btnInvitado.setOnClickListener {
            getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()

            getSharedPreferences("ConfigApp", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("modo_invitado", true)
                .apply()

            val volverAtras = intent.getBooleanExtra("volver_atras", false)
            if (volverAtras) {
                finish()
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }

        findViewById<LinearLayout>(R.id.navInicio)?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navExplorar)?.setOnClickListener {
            startActivity(Intent(this, pantalla_explorar::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navCarrito)?.setOnClickListener {
            startActivity(Intent(this, pantalla_carrito::class.java))
            finish()
        }
    }

    fun mostrarCargando(cargando: Boolean) {
        btnIniciarSesion.isEnabled = !cargando
        btnIniciarSesion.text = if (cargando) "INICIANDO SESIÓN..." else "INICIAR SESIÓN Y CONTINUAR"
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    fun loginExitoso(datos: dataLoginResponse) {
        val mensajeBienvenida = datos.mensaje.ifEmpty { "¡Bienvenido, ${datos.nombre ?: "usuario"}!" }
        Toast.makeText(this, mensajeBienvenida, Toast.LENGTH_SHORT).show()

        getSharedPreferences("ConfigApp", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("modo_invitado", false)
            .apply()

        val tipoUsuario = datos.tipoUsuario ?: "cliente"
        val rol = datos.rol ?: ""
        val idCliente = datos.idCliente ?: 0
        val idEmpleado = datos.idEmpleado ?: 0

        val prefs = getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("sesion_activa", true)
            putInt("id_cliente", idCliente)
            putInt("id_empleado", idEmpleado)
            putString("nombre", datos.nombre ?: "")
            putString("correo", datos.correo ?: "")
            putString("telefono", datos.telefono ?: "")
            putString("tipo_usuario", tipoUsuario)
            putString("rol", rol)
            apply()
        }

        val correoLogin = (datos.correo ?: etCorreo.text.toString()).trim()

        val esRepartidor = tipoUsuario.equals("repartidor", ignoreCase = true) ||
                rol.equals("repartidor", ignoreCase = true) ||
                tipoUsuario.equals("empleado", ignoreCase = true) ||
                rol.equals("empleado", ignoreCase = true) ||
                idEmpleado > 0 ||
                correoLogin.contains("repartidor", ignoreCase = true) ||
                correoLogin.contains("empleado", ignoreCase = true)

        val volverAtras = intent.getBooleanExtra("volver_atras", false)
        if (esRepartidor) {
            val intentRepartidor = Intent(this, pantalla_repartidor::class.java)
            intentRepartidor.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intentRepartidor)
            finish()
        } else if (volverAtras) {
            finish()
        } else {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::presentador.isInitialized) {
            presentador.onDestroy()
        }
    }
}