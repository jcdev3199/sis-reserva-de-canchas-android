package com.example.sis_reserva_de_canchas.logica

object ValidadorDatos {

    fun validarNombres(nombres: String): ResultadoOperacion {
        val limpio = nombres.trim()
        if (limpio.isEmpty()) {
            return ResultadoOperacion(false, "NOMBRES_VACIOS", "Los nombres son obligatorios")
        }
        val regexLetras = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")
        if (!regexLetras.matches(limpio)) {
            return ResultadoOperacion(false, "NOMBRES_INVALIDOS", "Los nombres solo deben contener letras del alfabeto")
        }
        return ResultadoOperacion(true, "OK", "Nombres válidos")
    }

    fun validarApellidos(apellidos: String): ResultadoOperacion {
        val limpio = apellidos.trim()
        if (limpio.isEmpty()) {
            return ResultadoOperacion(false, "APELLIDOS_VACIOS", "Los apellidos son obligatorios")
        }
        val regexLetras = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")
        if (!regexLetras.matches(limpio)) {
            return ResultadoOperacion(false, "APELLIDOS_INVALIDOS", "Los apellidos solo deben contener letras del alfabeto")
        }
        return ResultadoOperacion(true, "OK", "Apellidos válidos")
    }

    fun validarCi(ci: String): ResultadoOperacion {
        val limpio = ci.trim()
        if (limpio.isEmpty()) {
            return ResultadoOperacion(false, "CI_VACIO", "El número de CI es obligatorio")
        }
        val regexCi = Regex("^[0-9]{5,8}$")
        if (!regexCi.matches(limpio)) {
            return ResultadoOperacion(false, "CI_INVALIDO", "El CI debe tener entre 5 y 8 dígitos numéricos")
        }
        return ResultadoOperacion(true, "OK", "CI válido")
    }

    fun validarCelular(celular: String): ResultadoOperacion {
        val limpio = celular.trim()
        if (limpio.isEmpty()) {
            return ResultadoOperacion(false, "CELULAR_VACIO", "El número de celular es obligatorio")
        }
        val regexCelular = Regex("^[0-9]{8}$")
        if (!regexCelular.matches(limpio)) {
            return ResultadoOperacion(false, "CELULAR_INVALIDO", "El celular debe tener exactamente 8 dígitos")
        }
        return ResultadoOperacion(true, "OK", "Celular válido")
    }
}