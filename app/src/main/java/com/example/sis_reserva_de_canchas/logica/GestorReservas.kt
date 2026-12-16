package com.example.sis_reserva_de_canchas.logica

import com.example.sis_reserva_de_canchas.datos.BaseDatosHelper
import com.example.sis_reserva_de_canchas.modelos.Cliente
import com.example.sis_reserva_de_canchas.modelos.Reserva

class GestorReservas(private val baseDatos: BaseDatosHelper) {

    private val verificadorDisponibilidad = VerificadorDisponibilidad(baseDatos)
    private val registradorReserva = RegistradorReserva(baseDatos, verificadorDisponibilidad)

    fun iniciarSesion(nombreUsuario: String, clave: String): ResultadoOperacion {
        if (nombreUsuario.trim().isEmpty() || clave.isEmpty()) {
            return ResultadoOperacion(false, "CAMPOS_VACIOS", "Ingrese usuario y contraseña")
        }
        val usuario = baseDatos.buscarUsuarioPorNombre(nombreUsuario)
        if (usuario == null) {
            return ResultadoOperacion(false, "CREDENCIALES_INVALIDAS", "Usuario o contraseña incorrectos")
        }
        val claveValida = Seguridad.verificarClave(clave, usuario.hashClave)
        if (!claveValida) {
            return ResultadoOperacion(false, "CREDENCIALES_INVALIDAS", "Usuario o contraseña incorrectos")
        }
        return ResultadoOperacion(true, "ACCESO_PERMITIDO", "Bienvenido al sistema")
    }

    fun registrarCliente(nombres: String, apellidos: String, ci: String, celular: String): ResultadoOperacion {
        val resNombres = ValidadorDatos.validarNombres(nombres)
        if (!resNombres.exito) {
            return resNombres
        }
        val resApellidos = ValidadorDatos.validarApellidos(apellidos)
        if (!resApellidos.exito) {
            return resApellidos
        }
        val resCi = ValidadorDatos.validarCi(ci)
        if (!resCi.exito) {
            return resCi
        }
        val resCelular = ValidadorDatos.validarCelular(celular)
        if (!resCelular.exito) {
            return resCelular
        }
        if (baseDatos.existeClientePorCi(ci)) {
            return ResultadoOperacion(false, "CI_DUPLICADO", "Ya existe un cliente registrado con ese CI")
        }
        val nuevoCliente = Cliente(
            nombres = nombres.trim(),
            apellidos = apellidos.trim(),
            ci = ci.trim(),
            celular = celular.trim(),
            activo = true
        )
        val idGenerado = baseDatos.insertarCliente(nuevoCliente)
        if (idGenerado == -1L) {
            return ResultadoOperacion(false, "ERROR_GUARDADO", "No se pudo guardar el cliente")
        }
        return ResultadoOperacion(true, "CLIENTE_REGISTRADO", "Cliente registrado correctamente")
    }

    fun actualizarCliente(
        idCliente: Int,
        nombres: String,
        apellidos: String,
        ci: String,
        celular: String
    ): ResultadoOperacion {
        if (idCliente <= 0) {
            return ResultadoOperacion(false, "CLIENTE_INVALIDO", "Cliente no válido para editar")
        }
        val resNombres = ValidadorDatos.validarNombres(nombres)
        if (!resNombres.exito) {
            return resNombres
        }
        val resApellidos = ValidadorDatos.validarApellidos(apellidos)
        if (!resApellidos.exito) {
            return resApellidos
        }
        val resCi = ValidadorDatos.validarCi(ci)
        if (!resCi.exito) {
            return resCi
        }
        val resCelular = ValidadorDatos.validarCelular(celular)
        if (!resCelular.exito) {
            return resCelular
        }
        if (baseDatos.existeOtroClientePorCi(ci, idCliente)) {
            return ResultadoOperacion(false, "CI_DUPLICADO", "Otro cliente ya tiene registrado ese CI")
        }
        val clienteEditado = Cliente(
            idCliente = idCliente,
            nombres = nombres.trim(),
            apellidos = apellidos.trim(),
            ci = ci.trim(),
            celular = celular.trim()
        )
        val actualizado = baseDatos.actualizarCliente(clienteEditado)
        if (!actualizado) {
            return ResultadoOperacion(false, "ERROR_ACTUALIZAR", "No se pudo actualizar el cliente")
        }
        return ResultadoOperacion(true, "CLIENTE_ACTUALIZADO", "Cliente actualizado correctamente")
    }

    fun cambiarEstadoCliente(idCliente: Int, activar: Boolean): ResultadoOperacion {
        val cambiado = baseDatos.cambiarEstadoCliente(idCliente, activar)
        if (!cambiado) {
            return ResultadoOperacion(false, "ERROR_ESTADO", "No se pudo cambiar el estado del cliente")
        }
        val texto = if (activar) "Cliente activado correctamente" else "Cliente desactivado correctamente"
        return ResultadoOperacion(true, "ESTADO_ACTUALIZADO", texto)
    }

    fun verificarDisponibilidad(
        idCancha: Int,
        fecha: String,
        horaInicio: Int,
        horaFin: Int
    ): ResultadoOperacion {
        return verificadorDisponibilidad.verificar(idCancha, fecha, horaInicio, horaFin)
    }

    fun registrarReserva(
        idCliente: Int,
        idCancha: Int,
        fecha: String,
        horaInicio: Int,
        horaFin: Int
    ): ResultadoOperacion {
        return registradorReserva.registrar(idCliente, idCancha, fecha, horaInicio, horaFin)
    }

    fun cancelarReserva(idReserva: Int): ResultadoOperacion {
        if (idReserva <= 0) {
            return ResultadoOperacion(false, "RESERVA_INVALIDA", "Seleccione una reserva válida")
        }
        val cancelada = baseDatos.cancelarReserva(idReserva)
        if (!cancelada) {
            return ResultadoOperacion(false, "NO_CANCELADA", "La reserva ya estaba cancelada o no existe")
        }
        return ResultadoOperacion(true, "RESERVA_CANCELADA", "Reserva cancelada correctamente")
    }

    fun reactivarReserva(reserva: Reserva): ResultadoOperacion {
        if (reserva.idReserva <= 0) {
            return ResultadoOperacion(false, "RESERVA_INVALIDA", "Seleccione una reserva válida")
        }
        if (reserva.estado == "ACTIVA") {
            return ResultadoOperacion(false, "YA_ACTIVA", "La reserva ya se encuentra activa")
        }
        val disponibilidad = verificadorDisponibilidad.verificar(
            reserva.idCancha,
            reserva.fecha,
            reserva.horaInicio,
            reserva.horaFin
        )
        if (!disponibilidad.exito) {
            return ResultadoOperacion(false, "HORARIO_OCUPADO", "No se puede reactivar: el horario ya fue ocupado")
        }
        val reactivada = baseDatos.reactivarReserva(reserva.idReserva)
        if (!reactivada) {
            return ResultadoOperacion(false, "ERROR_REACTIVAR", "No se pudo reactivar la reserva")
        }
        return ResultadoOperacion(true, "RESERVA_REACTIVADA", "Reserva reactivada correctamente")
    }
}