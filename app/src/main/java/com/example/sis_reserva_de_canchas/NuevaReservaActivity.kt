package com.example.sis_reserva_de_canchas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper
import com.example.sis_reserva_de_canchas.logica.GestorReservas
import com.example.sis_reserva_de_canchas.modelos.Cancha
import com.example.sis_reserva_de_canchas.modelos.Cliente
import java.util.Calendar
import java.util.Locale

class NuevaReservaActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatosHelper
    private lateinit var gestorReservas: GestorReservas
    private lateinit var spCanchas: Spinner
    private lateinit var tvCostoTotal: TextView
    private var listaClientes: List<Cliente> = emptyList()
    private var listaCanchas: List<Cancha> = emptyList()
    private var horaInicioSeleccionada: Int = -1
    private var horaFinSeleccionada: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_reserva)

        baseDatos = BaseDatosHelper(this)
        gestorReservas = GestorReservas(baseDatos)

        val btnAtras = findViewById<Button>(R.id.btnAtras)
        val spClientes = findViewById<Spinner>(R.id.spClientes)
        spCanchas = findViewById(R.id.spCanchas)
        val etFechaReserva = findViewById<EditText>(R.id.etFechaReserva)
        val etHoraInicio = findViewById<EditText>(R.id.etHoraInicio)
        val etHoraFin = findViewById<EditText>(R.id.etHoraFin)
        tvCostoTotal = findViewById(R.id.tvCostoTotal)
        val tvMensajeReserva = findViewById<TextView>(R.id.tvMensajeReserva)
        val btnVerificarDisponibilidad = findViewById<Button>(R.id.btnVerificarDisponibilidad)
        val btnConfirmarReserva = findViewById<Button>(R.id.btnConfirmarReserva)

        btnAtras.setOnClickListener {
            finish()
        }

        listaClientes = baseDatos.obtenerClientesActivos()
        listaCanchas = baseDatos.obtenerCanchas()

        val textosClientes = if (listaClientes.isEmpty()) {
            listOf("Sin clientes activos")
        } else {
            listaClientes.map { "👤 ${it.nombres} ${it.apellidos} (CI: ${it.ci})" }
        }
        val adaptadorClientes = ArrayAdapter(this, R.layout.item_spinner, textosClientes)
        adaptadorClientes.setDropDownViewResource(R.layout.item_lista)
        spClientes.adapter = adaptadorClientes

        val textosCanchas = listaCanchas.map { "${obtenerIconoCancha(it.tipo)} ${it.nombre} - Bs ${it.precioHora}/h" }
        val adaptadorCanchas = ArrayAdapter(this, R.layout.item_spinner, textosCanchas)
        adaptadorCanchas.setDropDownViewResource(R.layout.item_lista)
        spCanchas.adapter = adaptadorCanchas

        spCanchas.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                actualizarCostoEstimado()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        etFechaReserva.setOnClickListener {
            val calendario = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, anio, mes, dia ->
                    val fechaFormateada = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)
                    etFechaReserva.setText(fechaFormateada)
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        etHoraInicio.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hora, minuto ->
                    horaInicioSeleccionada = hora * 60 + minuto
                    etHoraInicio.setText(formatearHora(horaInicioSeleccionada))
                    actualizarCostoEstimado()
                },
                12,
                0,
                true
            ).show()
        }

        etHoraFin.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hora, minuto ->
                    horaFinSeleccionada = hora * 60 + minuto
                    etHoraFin.setText(formatearHora(horaFinSeleccionada))
                    actualizarCostoEstimado()
                },
                14,
                0,
                true
            ).show()
        }

        btnVerificarDisponibilidad.setOnClickListener {
            val idCancha = if (listaCanchas.isNotEmpty()) listaCanchas[spCanchas.selectedItemPosition].idCancha else 0
            val fecha = etFechaReserva.text.toString()

            val resultado = gestorReservas.verificarDisponibilidad(idCancha, fecha, horaInicioSeleccionada, horaFinSeleccionada)
            mostrarResultado(tvMensajeReserva, resultado.exito, resultado.mensaje)
        }

        btnConfirmarReserva.setOnClickListener {
            val idCliente = if (listaClientes.isNotEmpty()) listaClientes[spClientes.selectedItemPosition].idCliente else 0
            val idCancha = if (listaCanchas.isNotEmpty()) listaCanchas[spCanchas.selectedItemPosition].idCancha else 0
            val fecha = etFechaReserva.text.toString()

            val resultado = gestorReservas.registrarReserva(idCliente, idCancha, fecha, horaInicioSeleccionada, horaFinSeleccionada)
            mostrarResultado(tvMensajeReserva, resultado.exito, resultado.mensaje)
        }
    }

    private fun formatearHora(minutosTotales: Int): String {
        val horas = minutosTotales / 60
        val minutos = minutosTotales % 60
        return String.format(Locale.US, "%02d:%02d", horas, minutos)
    }

    private fun actualizarCostoEstimado() {
        if (listaCanchas.isEmpty() || horaInicioSeleccionada < 0 || horaFinSeleccionada < 0) {
            tvCostoTotal.text = "💰 Total a pagar: Bs 0.00"
            return
        }
        val duracionMinutos = horaFinSeleccionada - horaInicioSeleccionada
        if (duracionMinutos <= 0) {
            tvCostoTotal.text = "💰 Total a pagar: Bs 0.00 (Rango inválido)"
            return
        }
        var bloquesHoras = duracionMinutos / 60
        if (duracionMinutos % 60 > 0) {
            bloquesHoras++
        }
        val cancha = listaCanchas[spCanchas.selectedItemPosition]
        val total = bloquesHoras * cancha.precioHora
        val totalFormateado = String.format(Locale.US, "%.2f", total)
        tvCostoTotal.text = "💰 Total a pagar: Bs $totalFormateado ($bloquesHoras h cobradas × Bs ${cancha.precioHora}/h)"
    }

    private fun obtenerIconoCancha(tipo: String): String {
        return when {
            tipo.contains("Fútbol", ignoreCase = true) -> "⚽"
            tipo.contains("Fútsal", ignoreCase = true) -> "🥅"
            tipo.contains("Wally", ignoreCase = true) -> "🏐"
            else -> "🏟️"
        }
    }

    private fun mostrarResultado(tv: TextView, exito: Boolean, mensaje: String) {
        tv.text = mensaje
        tv.visibility = View.VISIBLE
        if (exito) {
            tv.setTextColor(Color.parseColor("#4ADE80"))
        } else {
            tv.setTextColor(Color.parseColor("#F59E0B"))
        }
    }
}