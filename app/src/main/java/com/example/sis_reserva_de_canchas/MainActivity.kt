package com.example.sis_reserva_de_canchas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val nombreUsuario = intent.getStringExtra("NOMBRE_USUARIO") ?: "admin"
        val tvUsuarioActivo = findViewById<TextView>(R.id.tvUsuarioActivo)
        tvUsuarioActivo.text = "Usuario: $nombreUsuario"

        val btnIrClientes = findViewById<Button>(R.id.btnIrClientes)
        val btnIrNuevaReserva = findViewById<Button>(R.id.btnIrNuevaReserva)
        val btnIrReservas = findViewById<Button>(R.id.btnIrReservas)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        btnIrClientes.setOnClickListener {
            startActivity(Intent(this, ClientesActivity::class.java))
        }

        btnIrNuevaReserva.setOnClickListener {
            startActivity(Intent(this, NuevaReservaActivity::class.java))
        }

        btnIrReservas.setOnClickListener {
            startActivity(Intent(this, ReservasActivity::class.java))
        }

        btnCerrarSesion.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}