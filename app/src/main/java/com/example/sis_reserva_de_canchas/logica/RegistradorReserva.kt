package com.example.sis_reserva_de_canchas.logica

import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper
import com.example.sis_reserva_de_canchas.modelos.Reserva
import java.util.Locale

class RegistradorReserva(
    private val baseDatos: BaseDatosHelper,
    private val verificador: VerificadorDisponibilidad
) {

    fun registrar(
        idCliente: Int,
        idCancha: Int,
        fecha: String,
        horaInicio: Int,
        horaFin: Int
    ): ResultadoOperacion {
        if (idCliente <= 0) {
            return ResultadoOperacion(false, "CLIENTE_REQUERIDO", "Debe seleccionar un cliente válido")
        }
        if (idCancha <= 0) {
            return ResultadoOperacion(false, "CANCHA_REQUERIDA", "Debe seleccionar una cancha válida")
        }
        val disponibilidad = verificador.verificar(idCancha, fecha, horaInicio, horaFin)
        if (!disponibilidad.exito) {
            return disponibilidad
        }
        val duracionMinutos = horaFin - horaInicio
        var bloquesHoras = duracionMinutos / 60
        if (duracionMinutos % 60 > 0) {
            bloquesHoras++
        }
        val precioHora = baseDatos.obtenerPrecioCancha(idCancha)
        val costoTotal = bloquesHoras * precioHora
        val nuevaReserva = Reserva(
            idCliente = idCliente,
            idCancha = idCancha,
            fecha = fecha.trim(),
            horaInicio = horaInicio,
            horaFin = horaFin,
            estado = "ACTIVA",
            costoTotal = costoTotal
        )
        val idGenerado = baseDatos.insertarReserva(nuevaReserva)
        if (idGenerado == -1L) {
            return ResultadoOperacion(false, "ERROR_GUARDADO", "No se pudo guardar la reserva")
        }
        val costoTexto = String.format(Locale.US, "%.2f", costoTotal)
        return ResultadoOperacion(
            true,
            "RESERVA_REGISTRADA",
            "Reserva registrada (ID: $idGenerado | $bloquesHoras h | Total: Bs $costoTexto)"
        )
    }
}