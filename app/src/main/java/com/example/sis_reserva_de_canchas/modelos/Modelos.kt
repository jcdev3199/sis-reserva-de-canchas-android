package com.example.sis_reserva_de_canchas.modelos

data class Usuario(
    val idUsuario: Int = 0,
    val nombreUsuario: String,
    val hashClave: String,
    val rol: String
)

data class Cliente(
    val idCliente: Int = 0,
    val nombres: String,
    val apellidos: String,
    val ci: String,
    val celular: String,
    val activo: Boolean = true
)

data class Cancha(
    val idCancha: Int = 0,
    val nombre: String,
    val tipo: String,
    val precioHora: Double
)

data class Reserva(
    val idReserva: Int = 0,
    val idCliente: Int,
    val idCancha: Int,
    val fecha: String,
    val horaInicio: Int,
    val horaFin: Int,
    val estado: String,
    val costoTotal: Double = 0.0,
    val nombreCliente: String = "",
    val nombreCancha: String = "",
    val tipoCancha: String = ""
)