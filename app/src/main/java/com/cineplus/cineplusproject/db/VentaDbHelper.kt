package com.cineplus.cineplusproject.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import com.cineplus.cineplusproject.db.Venta_boleto.tbVenta

class VentaDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_VERSION = 4
        const val DATABASE_NAME = "CinePlus.db"
    }

    // Este método se llama solo la primera vez que se accede a la BD
    override fun onCreate(db: SQLiteDatabase) {
        val SQL_CREATE_VENTAS_TABLE = """
            CREATE TABLE ${tbVenta.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${tbVenta.COLUMN_PELICULA_ID} INTEGER NOT NULL,
                ${tbVenta.COLUMN_CINE_NOMBRE} TEXT NOT NULL,
                ${tbVenta.COLUMN_HORA_SELECCIONADA} TEXT NOT NULL,
                ${tbVenta.COLUMN_ASIENTOS_SELECCIONADOS} TEXT,
                ${tbVenta.COLUMN_ENTRADA_GENERAL} INTEGER,
                ${tbVenta.COLUMN_ENTRADA_CONADIS} INTEGER
            )
        """.trimIndent()
        db.execSQL(SQL_CREATE_VENTAS_TABLE)
    }

    // Este método se llama si incrementas DATABASE_VERSION (para actualizaciones)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Para simplificar, si hay una actualización mayor, simplemente recreamos la tabla.
        // Esto es seguro para una tabla temporal como la nuestra.
        db.execSQL("DROP TABLE IF EXISTS ${tbVenta.TABLE_NAME}")
        onCreate(db)
    }
}