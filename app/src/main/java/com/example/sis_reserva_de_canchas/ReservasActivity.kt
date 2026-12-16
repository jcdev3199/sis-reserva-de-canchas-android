package com.example.sis_reserva_de_canchas

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper
import com.example.sis_reserva_de_canchas.logica.GestorReservas
import com.example.sis_reserva_de_canchas.modelos.Cancha
import com.example.sis_reserva_de_canchas.modelos.Reserva
import java.util.Calendar
import java.util.Locale

class ReservasActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatosHelper
    private lateinit var gestorReservas: GestorReservas
    private lateinit var lvReservas: ListView
    private var listaCanchas: List<Cancha> = emptyList()
    private var listaReservas: List<Reserva> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservas)

        baseDatos = BaseDatosHelper(this)
        gestorReservas = GestorReservas(baseDatos)

        val btnAtras = findViewById<Button>(R.id.btnAtras)
        val spCanchaConsulta = findViewById<Spinner>(R.id.spCanchaConsulta)
        val etFechaConsulta = findViewById<EditText>(R.id.etFechaConsulta)
        val btnConsultarHorarios = findViewById<Button>(R.id.btnConsultarHorarios)
        val tvDisponibilidadResultado = findViewById<TextView>(R.id.tvDisponibilidadResultado)
        lvReservas = findViewById(R.id.lvReservas)

        btnAtras.setOnClickListener {
            finish()
        }

        listaCanchas = baseDatos.obtenerCanchas()
        val textosCanchas = listaCanchas.map { "${obtenerIconoCancha(it.tipo)} ${it.nombre}" }
        val adaptadorCanchas = ArrayAdapter(this, R.layout.item_spinner, textosCanchas)
        adaptadorCanchas.setDropDownViewResource(R.layout.item_lista)
        spCanchaConsulta.adapter = adaptadorCanchas

        etFechaConsulta.setOnClickListener {
            val calendario = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, anio, mes, dia ->
                    val fechaFormateada = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)
                    etFechaConsulta.setText(fechaFormateada)
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnConsultarHorarios.setOnClickListener {
            val fecha = etFechaConsulta.text.toString().trim()
            if (fecha.isEmpty()) {
                tvDisponibilidadResultado.text = "Debe seleccionar una fecha para consultar."
                return@setOnClickListener
            }
            val cancha = listaCanchas[spCanchaConsulta.selectedItemPosition]
            val ocupadas = baseDatos.obtenerReservasActivasPorCanchaYFecha(cancha.idCancha, fecha)
            val icono = obtenerIconoCancha(cancha.tipo)
            if (ocupadas.isEmpty()) {
                tvDisponibilidadResultado.text = "✅ $icono ${cancha.nombre} está libre todo el día $fecha (06:00 a 23:00)."
            } else {
                val rangos = ocupadas.joinToString(", ") { "${formatearHora(it.horaInicio)}-${formatearHora(it.horaFin)}" }
                tvDisponibilidadResultado.text = "🕒 $icono Horarios ocupados el $fecha: $rangos"
            }
        }

        cargarListaReservas()

        lvReservas.setOnItemClickListener { _, _, posicion, _ ->
            val reservaSeleccionada = listaReservas[posicion]
            val costoFormateado = String.format(Locale.US, "%.2f", reservaSeleccionada.costoTotal)
            val rangoTexto = "${formatearHora(reservaSeleccionada.horaInicio)} a ${formatearHora(reservaSeleccionada.horaFin)}"
            if (reservaSeleccionada.estado == "ACTIVA") {
                AlertDialog.Builder(this)
                    .setTitle("Cancelar Reserva #${reservaSeleccionada.idReserva}")
                    .setMessage("¿Desea cancelar la reserva de ${reservaSeleccionada.nombreCliente} en ${reservaSeleccionada.nombreCancha} (${reservaSeleccionada.fecha} de $rangoTexto | Bs $costoFormateado)?")
                    .setPositiveButton("Sí, cancelar") { _, _ ->
                        val resultado = gestorReservas.cancelarReserva(reservaSeleccionada.idReserva)
                        Toast.makeText(this, resultado.mensaje, Toast.LENGTH_SHORT).show()
                        cargarListaReservas()
                    }
                    .setNegativeButton("No", null)
                    .show()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Reactivar Reserva #${reservaSeleccionada.idReserva}")
                    .setMessage("¿Desea reactivar la reserva de ${reservaSeleccionada.nombreCliente} en ${reservaSeleccionada.nombreCancha} (${reservaSeleccionada.fecha} de $rangoTexto | Bs $costoFormateado)?")
                    .setPositiveButton("Sí, reactivar") { _, _ ->
                        val resultado = gestorReservas.reactivarReserva(reservaSeleccionada)
                        Toast.makeText(this, resultado.mensaje, Toast.LENGTH_SHORT).show()
                        cargarListaReservas()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
        }
    }

    private fun formatearHora(minutosTotales: Int): String {
        val horas = minutosTotales / 60
        val minutos = minutosTotales % 60
        return String.format(Locale.US, "%02d:%02d", horas, minutos)
    }

    private fun obtenerIconoCancha(tipo: String): String {
        return when {
            tipo.contains("Fútbol", ignoreCase = true) -> "⚽"
            tipo.contains("Fútsal", ignoreCase = true) -> "🥅"
            tipo.contains("Wally", ignoreCase = true) -> "🏐"
            else -> "🏟️"
        }
    }

    private fun cargarListaReservas() {
        listaReservas = baseDatos.obtenerTodasLasReservas()
        val textos = listaReservas.map {
            val marcaEstado = if (it.estado == "ACTIVA") "🟢 ACTIVA" else "🔴 CANCELADA"
            val iconoCancha = obtenerIconoCancha(it.tipoCancha)
            val costoFormateado = String.format(Locale.US, "%.2f", it.costoTotal)
            val rango = "${formatearHora(it.horaInicio)} - ${formatearHora(it.horaFin)}"
            "#${it.idReserva}  $marcaEstado  |  $iconoCancha ${it.nombreCancha}\n👤 ${it.nombreCliente}  •  📅 ${it.fecha} ($rango)  •  💰 Bs $costoFormateado"
        }
        lvReservas.adapter = ArrayAdapter(this, R.layout.item_lista, textos)
    }
}