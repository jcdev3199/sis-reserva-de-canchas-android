package com.example.sis_reserva_de_canchas.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.sis_reserva_de_canchas.logica.Seguridad
import com.example.sis_reserva_de_canchas.modelos.Cancha
import com.example.sis_reserva_de_canchas.modelos.Cliente
import com.example.sis_reserva_de_canchas.modelos.Reserva
import com.example.sis_reserva_de_canchas.modelos.Usuario

class BaseDatosHelper(contexto: Context) : SQLiteOpenHelper(contexto, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        private const val NOMBRE_BD = "reserva_canchas.db"
        private const val VERSION_BD = 5
    }

    override fun onConfigure(bd: SQLiteDatabase) {
        super.onConfigure(bd)
        bd.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(bd: SQLiteDatabase) {
        bd.execSQL(
            """
            CREATE TABLE usuarios (
                id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_usuario TEXT NOT NULL UNIQUE,
                hash_clave TEXT NOT NULL,
                rol TEXT NOT NULL
            )
            """.trimIndent()
        )

        bd.execSQL(
            """
            CREATE TABLE clientes (
                id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombres TEXT NOT NULL,
                apellidos TEXT NOT NULL,
                ci TEXT NOT NULL UNIQUE,
                celular TEXT NOT NULL,
                activo INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        bd.execSQL(
            """
            CREATE TABLE canchas (
                id_cancha INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL UNIQUE,
                tipo TEXT NOT NULL,
                precio_hora REAL NOT NULL
            )
            """.trimIndent()
        )

        bd.execSQL(
            """
            CREATE TABLE reservas (
                id_reserva INTEGER PRIMARY KEY AUTOINCREMENT,
                id_cliente INTEGER NOT NULL,
                id_cancha INTEGER NOT NULL,
                fecha TEXT NOT NULL,
                hora_inicio INTEGER NOT NULL,
                hora_fin INTEGER NOT NULL,
                estado TEXT NOT NULL,
                costo_total REAL NOT NULL DEFAULT 0.0,
                FOREIGN KEY(id_cliente) REFERENCES clientes(id_cliente),
                FOREIGN KEY(id_cancha) REFERENCES canchas(id_cancha)
            )
            """.trimIndent()
        )

        insertarDatosIniciales(bd)
    }

    override fun onUpgrade(bd: SQLiteDatabase, versionAnterior: Int, versionNueva: Int) {
        bd.execSQL("DROP TABLE IF EXISTS reservas")
        bd.execSQL("DROP TABLE IF EXISTS canchas")
        bd.execSQL("DROP TABLE IF EXISTS clientes")
        bd.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(bd)
    }

    private fun insertarDatosIniciales(bd: SQLiteDatabase) {
        val admin = ContentValues().apply {
            put("nombre_usuario", "admin")
            put("hash_clave", Seguridad.generarHash("admin123"))
            put("rol", "ADMINISTRADOR")
        }
        bd.insert("usuarios", null, admin)

        val canchasIniciales = listOf(
            Triple("Cancha 1 - Principal", "Fútbol 7", 120.0),
            Triple("Cancha 2 - Techada", "Fútsal", 100.0),
            Triple("Cancha 3 - Auxiliar", "Wally", 80.0)
        )

        for (cancha in canchasIniciales) {
            val valores = ContentValues().apply {
                put("nombre", cancha.first)
                put("tipo", cancha.second)
                put("precio_hora", cancha.third)
            }
            bd.insert("canchas", null, valores)
        }
    }

    fun buscarUsuarioPorNombre(nombreUsuario: String): Usuario? {
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            "SELECT id_usuario, nombre_usuario, hash_clave, rol FROM usuarios WHERE nombre_usuario = ?",
            arrayOf(nombreUsuario.trim().lowercase())
        )
        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = Usuario(
                idUsuario = cursor.getInt(0),
                nombreUsuario = cursor.getString(1),
                hashClave = cursor.getString(2),
                rol = cursor.getString(3)
            )
        }
        cursor.close()
        return usuario
    }

    fun insertarCliente(cliente: Cliente): Long {
        val bd = writableDatabase
        val valores = ContentValues().apply {
            put("nombres", cliente.nombres.trim())
            put("apellidos", cliente.apellidos.trim())
            put("ci", cliente.ci.trim())
            put("celular", cliente.celular.trim())
            put("activo", 1)
        }
        return bd.insert("clientes", null, valores)
    }

    fun actualizarCliente(cliente: Cliente): Boolean {
        val bd = writableDatabase
        val valores = ContentValues().apply {
            put("nombres", cliente.nombres.trim())
            put("apellidos", cliente.apellidos.trim())
            put("ci", cliente.ci.trim())
            put("celular", cliente.celular.trim())
        }
        val filas = bd.update(
            "clientes",
            valores,
            "id_cliente = ?",
            arrayOf(cliente.idCliente.toString())
        )
        return filas > 0
    }

    fun cambiarEstadoCliente(idCliente: Int, activo: Boolean): Boolean {
        val bd = writableDatabase
        val valores = ContentValues().apply {
            put("activo", if (activo) 1 else 0)
        }
        val filas = bd.update(
            "clientes",
            valores,
            "id_cliente = ?",
            arrayOf(idCliente.toString())
        )
        return filas > 0
    }

    fun existeClientePorCi(ci: String): Boolean {
        val bd = readableDatabase
        val cursor = bd.rawQuery("SELECT 1 FROM clientes WHERE ci = ?", arrayOf(ci.trim()))
        val existe = cursor.moveToFirst()
        cursor.close()
        return existe
    }

    fun existeOtroClientePorCi(ci: String, idExcluir: Int): Boolean {
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            "SELECT 1 FROM clientes WHERE ci = ? AND id_cliente != ?",
            arrayOf(ci.trim(), idExcluir.toString())
        )
        val existe = cursor.moveToFirst()
        cursor.close()
        return existe
    }

    fun obtenerClientes(): List<Cliente> {
        val lista = mutableListOf<Cliente>()
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            "SELECT id_cliente, nombres, apellidos, ci, celular, activo FROM clientes ORDER BY activo DESC, apellidos ASC, nombres ASC",
            null
        )
        while (cursor.moveToNext()) {
            lista.add(
                Cliente(
                    idCliente = cursor.getInt(0),
                    nombres = cursor.getString(1),
                    apellidos = cursor.getString(2),
                    ci = cursor.getString(3),
                    celular = cursor.getString(4),
                    activo = cursor.getInt(5) == 1
                )
            )
        }
        cursor.close()
        return lista
    }

    fun obtenerClientesActivos(): List<Cliente> {
        val lista = mutableListOf<Cliente>()
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            "SELECT id_cliente, nombres, apellidos, ci, celular, activo FROM clientes WHERE activo = 1 ORDER BY apellidos ASC, nombres ASC",
            null
        )
        while (cursor.moveToNext()) {
            lista.add(
                Cliente(
                    idCliente = cursor.getInt(0),
                    nombres = cursor.getString(1),
                    apellidos = cursor.getString(2),
                    ci = cursor.getString(3),
                    celular = cursor.getString(4),
                    activo = true
                )
            )
        }
        cursor.close()
        return lista
    }

    fun obtenerCanchas(): List<Cancha> {
        val lista = mutableListOf<Cancha>()
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            "SELECT id_cancha, nombre, tipo, precio_hora FROM canchas ORDER BY id_cancha ASC",
            null
        )
        while (cursor.moveToNext()) {
            lista.add(
                Cancha(
                    idCancha = cursor.getInt(0),
                    nombre = cursor.getString(1),
                    tipo = cursor.getString(2),
                    precioHora = cursor.getDouble(3)
                )
            )
        }
        cursor.close()
        return lista
    }

    fun obtenerPrecioCancha(idCancha: Int): Double {
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            "SELECT precio_hora FROM canchas WHERE id_cancha = ?",
            arrayOf(idCancha.toString())
        )
        var precio = 0.0
        if (cursor.moveToFirst()) {
            precio = cursor.getDouble(0)
        }
        cursor.close()
        return precio
    }

    fun obtenerReservasActivasPorCanchaYFecha(idCancha: Int, fecha: String): List<Reserva> {
        val lista = mutableListOf<Reserva>()
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            """
            SELECT id_reserva, id_cliente, id_cancha, fecha, hora_inicio, hora_fin, estado, costo_total
            FROM reservas
            WHERE id_cancha = ? AND fecha = ? AND estado = 'ACTIVA'
            """.trimIndent(),
            arrayOf(idCancha.toString(), fecha.trim())
        )
        while (cursor.moveToNext()) {
            lista.add(
                Reserva(
                    idReserva = cursor.getInt(0),
                    idCliente = cursor.getInt(1),
                    idCancha = cursor.getInt(2),
                    fecha = cursor.getString(3),
                    horaInicio = cursor.getInt(4),
                    horaFin = cursor.getInt(5),
                    estado = cursor.getString(6),
                    costoTotal = cursor.getDouble(7)
                )
            )
        }
        cursor.close()
        return lista
    }

    fun insertarReserva(reserva: Reserva): Long {
        val bd = writableDatabase
        val valores = ContentValues().apply {
            put("id_cliente", reserva.idCliente)
            put("id_cancha", reserva.idCancha)
            put("fecha", reserva.fecha.trim())
            put("hora_inicio", reserva.horaInicio)
            put("hora_fin", reserva.horaFin)
            put("estado", "ACTIVA")
            put("costo_total", reserva.costoTotal)
        }
        return bd.insert("reservas", null, valores)
    }

    fun obtenerTodasLasReservas(): List<Reserva> {
        val lista = mutableListOf<Reserva>()
        val bd = readableDatabase
        val cursor = bd.rawQuery(
            """
            SELECT r.id_reserva, r.id_cliente, r.id_cancha, r.fecha, r.hora_inicio, r.hora_fin, r.estado,
                   r.costo_total, (c.nombres || ' ' || c.apellidos), ca.nombre, ca.tipo
            FROM reservas r
            INNER JOIN clientes c ON r.id_cliente = c.id_cliente
            INNER JOIN canchas ca ON r.id_cancha = ca.id_cancha
            ORDER BY r.fecha DESC, r.hora_inicio ASC
            """.trimIndent(),
            null
        )
        while (cursor.moveToNext()) {
            lista.add(
                Reserva(
                    idReserva = cursor.getInt(0),
                    idCliente = cursor.getInt(1),
                    idCancha = cursor.getInt(2),
                    fecha = cursor.getString(3),
                    horaInicio = cursor.getInt(4),
                    horaFin = cursor.getInt(5),
                    estado = cursor.getString(6),
                    costoTotal = cursor.getDouble(7),
                    nombreCliente = cursor.getString(8),
                    nombreCancha = cursor.getString(9),
                    tipoCancha = cursor.getString(10)
                )
            )
        }
        cursor.close()
        return lista
    }

    fun cancelarReserva(idReserva: Int): Boolean {
        val bd = writableDatabase
        val valores = ContentValues().apply {
            put("estado", "CANCELADA")
        }
        val filas = bd.update(
            "reservas",
            valores,
            "id_reserva = ? AND estado = 'ACTIVA'",
            arrayOf(idReserva.toString())
        )
        return filas > 0
    }

    fun reactivarReserva(idReserva: Int): Boolean {
        val bd = writableDatabase
        val valores = ContentValues().apply {
            put("estado", "ACTIVA")
        }
        val filas = bd.update(
            "reservas",
            valores,
            "id_reserva = ? AND estado = 'CANCELADA'",
            arrayOf(idReserva.toString())
        )
        return filas > 0
    }
}