package com.example.stockflow.domain.model

enum class TipoMovimiento(val apiKey: String, val label: String) {
    STOCK_INICIAL("StockInicial", "Stock Inicial"),
    ENTRADA("Entrada", "Entrada"),
    SALIDA("Salida", "Salida"),
    AJUSTE_POSITIVO("AjustePositivo", "Ajuste Positivo"),
    AJUSTE_NEGATIVO("AjusteNegativo", "Ajuste Negativo");

    companion object {
        fun fromApiKey(value: String?): TipoMovimiento {
            return entries.find {
                it.apiKey.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
            } ?: ENTRADA
        }
    }
}