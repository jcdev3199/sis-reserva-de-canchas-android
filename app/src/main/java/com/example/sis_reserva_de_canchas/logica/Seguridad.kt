package com.example.sis_reserva_de_canchas.logica

import java.security.MessageDigest

object Seguridad {

    private const val SAL = "CanchasUMSA2026"

    fun generarHash(clavePlana: String): String {
        val textoConSal = clavePlana + SAL
        val bytes = MessageDigest.getInstance("SHA-256").digest(textoConSal.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verificarClave(claveIngresada: String, hashGuardado: String): Boolean {
        return generarHash(claveIngresada) == hashGuardado
    }
}