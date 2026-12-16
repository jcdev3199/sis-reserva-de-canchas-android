package com.example.sis_reserva_de_canchas.logica

import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper

class VerificadorDisponibilidad(private val baseDatos: BaseDatosHelper) {

    companion object {
        const val MINUTO_APERTURA = 360
        const val MINUTO_CIERRE = 1380
    }

    fun verificar(
        idCancha: Int,
        fecha: String,
        horaInicio: Int,
        horaFin: Int
    ): ResultadoOperacion {
        if (fecha.trim().isEmpty()) {
            return ResultadoOperacion(false, "FECHA_REQUERIDA", "Debe ingresar una fecha")
        }
        if (horaInicio < MINUTO_APERTURA || horaFin > MINUTO_CIERRE) {
            return ResultadoOperacion(false, "FUERA_DE_HORARIO", "El horario permitido es de 06:00 a 23:00")
        }
        if (horaInicio >= horaFin) {
            return ResultadoOperacion(false, "RANGO_INVALIDO", "La hora de fin debe ser mayor a la hora de inicio")
        }
        val reservasActivas = baseDatos.obtenerReservasActivasPorCanchaYFecha(idCancha, fecha)
        for (reserva in reservasActivas) {
            if (horaInicio < reserva.horaFin && horaFin > reserva.horaInicio) {
                return ResultadoOperacion(false, "HORARIO_OCUPADO", "La cancha ya está reservada en ese horario")
            }
        }
        return ResultadoOperacion(true, "DISPONIBLE", "La cancha está disponible en ese horario")
    }
}