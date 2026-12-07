package com.example.agenda20.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.agenda20.contacto.Contacto

// Clase para hacer las querys y el crud
class SqliteAgendaRepository(context: Context) : AgendaRepository {

    private val dbHelper = AgendaDbHelper(context.applicationContext)

    // Obtengo una lista tipo contacto con todos los contactos
    override fun obtenerTodos(onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                AgendaDbHelper.TABLE_CONTACTOS,
                null,
                null,
                null,
                null,
                null,
                "${AgendaDbHelper.COLUMN_NOMBRE} ASC"
            )
            val lista = cursorToLista(cursor)
            onOk(lista)
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Error al obtener contactos de SQLite")
        }
    }

    // Para buscar por nombre
    override fun buscar(texto: String, onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.readableDatabase
            val queryText = "%${texto.trim()}%"
            val cursor = db.query(
                AgendaDbHelper.TABLE_CONTACTOS,
                null,
                "${AgendaDbHelper.COLUMN_NOMBRE} LIKE ?",
                arrayOf(queryText),
                null,
                null,
                "${AgendaDbHelper.COLUMN_NOMBRE} ASC"
            )
            val lista = cursorToLista(cursor)
            onOk(lista)
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Error al buscar contacto en SQLite")
        }
    }

    override fun obtenerPorId(id: String, onOk: (Contacto?) -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                AgendaDbHelper.TABLE_CONTACTOS,
                null,
                "${AgendaDbHelper.COLUMN_ID} = ?",
                arrayOf(id),
                null,
                null,
                null
            )
            val lista = cursorToLista(cursor)
            onOk(lista.firstOrNull())
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Error al obtener contacto por id en SQLite")
        }
    }

    // Guardar los contactos nuevos o editarlos si existe su id
    override fun guardar(contacto: Contacto, onOk: () -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(AgendaDbHelper.COLUMN_NOMBRE, contacto.nombre)
                put(AgendaDbHelper.COLUMN_TELEFONO, contacto.telefono)
                put(AgendaDbHelper.COLUMN_EMAIL, contacto.email)
                put(AgendaDbHelper.COLUMN_CATEGORIA, contacto.categoria)
                put(AgendaDbHelper.COLUMN_FAVORITO, if (contacto.favorito) 1 else 0)
                put(AgendaDbHelper.COLUMN_NOTAS, contacto.notas)
            }

            if (contacto.id.isBlank()) {
                // Nuevo contacto: Insertar
                val newRowId = db.insert(AgendaDbHelper.TABLE_CONTACTOS, null, values)
                if (newRowId != -1L) {
                    onOk()
                } else {
                    onError("Error al insertar el nuevo contacto en la base de datos")
                }
            } else {
                // Editar contacto existente: Actualizar
                val rowsAffected = db.update(
                    AgendaDbHelper.TABLE_CONTACTOS,
                    values,
                    "${AgendaDbHelper.COLUMN_ID} = ?",
                    arrayOf(contacto.id)
                )
                if (rowsAffected > 0) {
                    onOk()
                } else {
                    onError("No se encontró el contacto a actualizar")
                }
            }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Error al guardar contacto en SQLite")
        }
    }

    override fun eliminar(id: String, onOk: () -> Unit, onError: (String) -> Unit) {
        try {
            val db = dbHelper.writableDatabase
            val rowsDeleted = db.delete(
                AgendaDbHelper.TABLE_CONTACTOS,
                "${AgendaDbHelper.COLUMN_ID} = ?",
                arrayOf(id)
            )
            if (rowsDeleted > 0) {
                onOk()
            } else {
                onError("No se encontró el contacto a eliminar")
            }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Error al eliminar contacto de SQLite")
        }
    }

    private fun cursorToLista(cursor: Cursor): List<Contacto> {
        val lista = mutableListOf<Contacto>()
        cursor.use { c ->
            val idIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_ID)
            val nombreIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_NOMBRE)
            val telefonoIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_TELEFONO)
            val emailIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_EMAIL)
            val categoriaIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_CATEGORIA)
            val favoritoIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_FAVORITO)
            val notasIndex = c.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_NOTAS)

            while (c.moveToNext()) {
                val emailRaw = c.getString(emailIndex)
                val notasRaw = c.getString(notasIndex)

                val contacto = Contacto(
                    id = c.getLong(idIndex).toString(),
                    nombre = c.getString(nombreIndex),
                    telefono = c.getString(telefonoIndex),
                    email = if (emailRaw.isNullOrBlank()) null else emailRaw,
                    categoria = c.getString(categoriaIndex) ?: "Otros",
                    favorito = c.getInt(favoritoIndex) == 1,
                    notas = if (notasRaw.isNullOrBlank()) null else notasRaw
                )
                lista.add(contacto)
            }
        }
        return lista
    }
}
