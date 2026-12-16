package com.example.sis_reserva_de_canchas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper
import com.example.sis_reserva_de_canchas.logica.GestorReservas

class LoginActivity : AppCompatActivity() {

    private lateinit var gestorReservas: GestorReservas

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val baseDatos = BaseDatosHelper(this)
        gestorReservas = GestorReservas(baseDatos)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etClave = findViewById<EditText>(R.id.etClave)
        val tvErrorLogin = findViewById<TextView>(R.id.tvErrorLogin)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)

        btnIniciarSesion.setOnClickListener {
            val usuario = etUsuario.text.toString()
            val clave = etClave.text.toString()

            val resultado = gestorReservas.iniciarSesion(usuario, clave)
            if (resultado.exito) {
                tvErrorLogin.visibility = View.GONE
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("NOMBRE_USUARIO", usuario.trim().lowercase())
                startActivity(intent)
                finish()
            } else {
                tvErrorLogin.text = resultado.mensaje
                tvErrorLogin.visibility = View.VISIBLE
            }
        }
    }
}
