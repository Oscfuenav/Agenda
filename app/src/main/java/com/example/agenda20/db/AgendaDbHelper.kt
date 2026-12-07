package com.example.agenda20.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AgendaDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    // Variables de la clase que no quiero que cambien nunca
    companion object {
        const val DATABASE_NAME = "agenda.db"
        const val DATABASE_VERSION = 1

        const val TABLE_CONTACTOS = "contactos"
        const val COLUMN_ID = "id"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_TELEFONO = "telefono"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_CATEGORIA = "categoria"
        const val COLUMN_FAVORITO = "favorito"
        const val COLUMN_NOTAS = "notas"
    }

    // Metodo para crear la tabla y sus columnas si no existe
    override fun onCreate(db: SQLiteDatabase) {
        val createTableSql = """
            CREATE TABLE $TABLE_CONTACTOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_TELEFONO TEXT NOT NULL,
                $COLUMN_EMAIL TEXT,
                $COLUMN_CATEGORIA TEXT NOT NULL DEFAULT 'Otros',
                $COLUMN_FAVORITO INTEGER NOT NULL DEFAULT 0,
                $COLUMN_NOTAS TEXT
            )
        """.trimIndent()
        db.execSQL(createTableSql)
    }

    // Esto para cuando cambio la versión de la base de datos
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTOS")
        onCreate(db)
    }
}
