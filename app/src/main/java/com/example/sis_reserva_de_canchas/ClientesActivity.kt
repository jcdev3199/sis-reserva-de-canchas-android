package com.example.sis_reserva_de_canchas

import android.graphics.Color
import android.os.Bundle
import android.text.InputFilter
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper
import com.example.sis_reserva_de_canchas.logica.GestorReservas
import com.example.sis_reserva_de_canchas.modelos.Cliente

class ClientesActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatosHelper
    private lateinit var gestorReservas: GestorReservas
    private lateinit var lvClientes: ListView
    private lateinit var etNombresCliente: EditText
    private lateinit var etApellidosCliente: EditText
    private lateinit var etCiCliente: EditText
    private lateinit var etCelularCliente: EditText
    private lateinit var tvMensajeCliente: TextView
    private lateinit var btnGuardarCliente: Button
    private lateinit var llBotonesEdicion: LinearLayout
    private var listaClientes: List<Cliente> = emptyList()
    private var idClienteEnEdicion: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clientes)

        baseDatos = BaseDatosHelper(this)
        gestorReservas = GestorReservas(baseDatos)

        val btnAtras = findViewById<Button>(R.id.btnAtras)
        etNombresCliente = findViewById(R.id.etNombresCliente)
        etApellidosCliente = findViewById(R.id.etApellidosCliente)
        etCiCliente = findViewById(R.id.etCiCliente)
        etCelularCliente = findViewById(R.id.etCelularCliente)
        tvMensajeCliente = findViewById(R.id.tvMensajeCliente)
        btnGuardarCliente = findViewById(R.id.btnGuardarCliente)
        llBotonesEdicion = findViewById(R.id.llBotonesEdicion)
        val btnActualizarCliente = findViewById<Button>(R.id.btnActualizarCliente)
        val btnCancelarEdicion = findViewById<Button>(R.id.btnCancelarEdicion)
        lvClientes = findViewById(R.id.lvClientes)

        btnAtras.setOnClickListener {
            finish()
        }

        val filtroSoloLetras = InputFilter { fuente, inicio, fin, _, _, _ ->
            val resultado = StringBuilder()
            for (i in inicio until fin) {
                val caracter = fuente[i]
                if (caracter.isLetter() || caracter == ' ') {
                    resultado.append(caracter)
                }
            }
            if (resultado.length == fin - inicio) null else resultado.toString()
        }

        etNombresCliente.filters = arrayOf(filtroSoloLetras)
        etApellidosCliente.filters = arrayOf(filtroSoloLetras)
        etCiCliente.filters = arrayOf(InputFilter.LengthFilter(8))
        etCelularCliente.filters = arrayOf(InputFilter.LengthFilter(8))

        cargarListaClientes()

        btnGuardarCliente.setOnClickListener {
            val resultado = gestorReservas.registrarCliente(
                etNombresCliente.text.toString(),
                etApellidosCliente.text.toString(),
                etCiCliente.text.toString(),
                etCelularCliente.text.toString()
            )
            mostrarMensaje(resultado.exito, resultado.mensaje)
            if (resultado.exito) {
                limpiarFormulario()
                cargarListaClientes()
            }
        }

        btnActualizarCliente.setOnClickListener {
            val resultado = gestorReservas.actualizarCliente(
                idClienteEnEdicion,
                etNombresCliente.text.toString(),
                etApellidosCliente.text.toString(),
                etCiCliente.text.toString(),
                etCelularCliente.text.toString()
            )
            mostrarMensaje(resultado.exito, resultado.mensaje)
            if (resultado.exito) {
                salirModoEdicion()
                cargarListaClientes()
            }
        }

        btnCancelarEdicion.setOnClickListener {
            salirModoEdicion()
            tvMensajeCliente.visibility = View.GONE
        }

        lvClientes.setOnItemClickListener { _, _, posicion, _ ->
            val cliente = listaClientes[posicion]
            val textoEstado = if (cliente.activo) "Desactivar cliente" else "Activar cliente"
            val opciones = arrayOf("Editar cliente", textoEstado)

            AlertDialog.Builder(this)
                .setTitle("${cliente.nombres} ${cliente.apellidos}")
                .setItems(opciones) { _, opcion ->
                    if (opcion == 0) {
                        entrarModoEdicion(cliente)
                    } else {
                        val resultado = gestorReservas.cambiarEstadoCliente(cliente.idCliente, !cliente.activo)
                        Toast.makeText(this, resultado.mensaje, Toast.LENGTH_SHORT).show()
                        cargarListaClientes()
                    }
                }
                .show()
        }
    }

    private fun entrarModoEdicion(cliente: Cliente) {
        idClienteEnEdicion = cliente.idCliente
        etNombresCliente.setText(cliente.nombres)
        etApellidosCliente.setText(cliente.apellidos)
        etCiCliente.setText(cliente.ci)
        etCelularCliente.setText(cliente.celular)
        btnGuardarCliente.visibility = View.GONE
        llBotonesEdicion.visibility = View.VISIBLE
        tvMensajeCliente.visibility = View.GONE
    }

    private fun salirModoEdicion() {
        idClienteEnEdicion = -1
        limpiarFormulario()
        llBotonesEdicion.visibility = View.GONE
        btnGuardarCliente.visibility = View.VISIBLE
    }

    private fun limpiarFormulario() {
        etNombresCliente.text.clear()
        etApellidosCliente.text.clear()
        etCiCliente.text.clear()
        etCelularCliente.text.clear()
    }

    private fun mostrarMensaje(exito: Boolean, mensaje: String) {
        tvMensajeCliente.text = mensaje
        tvMensajeCliente.visibility = View.VISIBLE
        if (exito) {
            tvMensajeCliente.setTextColor(Color.parseColor("#4ADE80"))
        } else {
            tvMensajeCliente.setTextColor(Color.parseColor("#F59E0B"))
        }
    }

    private fun cargarListaClientes() {
        listaClientes = baseDatos.obtenerClientes()
        val textos = listaClientes.map {
            val estado = if (it.activo) "🟢 ACTIVO" else "🔴 INACTIVO"
            "$estado  •  👤 ${it.nombres} ${it.apellidos}\nCI: ${it.ci}  |  Cel: ${it.celular}"
        }
        val adaptador = ArrayAdapter(this, R.layout.item_lista, textos)
        lvClientes.adapter = adaptador
    }
}