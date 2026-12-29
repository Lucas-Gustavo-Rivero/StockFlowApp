package com.example.stockflow.presentacion.components

import androidx.compose.ui.graphics.Color

enum class EstadoStockBadge(
    val texto: String,
    val colorFondo: Color,
    val colorTexto: Color
){
    AGOTADO(
        texto = "Sin stock",
        colorFondo = Color(0xFFFF9C9C),
        colorTexto = Color(0xFF810000)
    ),
    STOCK_BAJO(
        texto = "Stock bajo",
        colorFondo = Color(0xFFFAE1A0),
        colorTexto = Color(0xFF755800)
    ),
    EN_STOCK(
        texto = "En stock",
        colorFondo = Color(0xFFB9FAB5),
        colorTexto = Color(0xFF065900)
    );

    companion object {
        fun calcularEstado(stockActual: Int, stockMinimo: Int): EstadoStockBadge {
            return when {
                stockActual == 0 -> AGOTADO
                stockActual <= stockMinimo -> STOCK_BAJO
                else -> EN_STOCK
            }
        }
    }
}