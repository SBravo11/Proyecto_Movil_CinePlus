package com.cineplus.cineplusproject.db

import android.provider.BaseColumns

object Venta_boleto {
    object tbVenta : BaseColumns {
        const val TABLE_NAME = "venta_temporal"
        const val COLUMN_PELICULA_ID = "pelicula_id"
        const val COLUMN_CINE_NOMBRE = "cine_nombre"
        const val COLUMN_HORA_SELECCIONADA = "hora_seleccionada"
        const val COLUMN_ASIENTOS_SELECCIONADOS = "asientos_seleccionados"
        // --- COLUMNAS DE ENTRADAS ACTUALIZADAS ---
        const val COLUMN_ENTRADA_GENERAL = "entrada_general"
        const val COLUMN_ENTRADA_CONADIS = "entrada_conadis"
    }
}
