package com.example.stockflow.domain.model

enum class MotivoMovimiento(val apiKey: String, val label: String) {
    VENTA("Venta", "Venta"),
    PERDIDA("Perdida", "Pérdida"),
    DETERIORO("Deterioro", "Deterioro"),
    VENCIMIENTO("Vencimiento", "Vencimiento"),
    CORRECCION_INVENTARIO("CorreccionInventario", "Corrección de Inventario"),
    REPOSICION("Reposicion", "Reposición"),
    DEVOLUCION("Devolucion", "Devolución"),
    OTRO("Otro", "Otro");

    companion object {
        fun fromApiKey(value: String?): MotivoMovimiento? {
            if (value.isNullOrBlank()) return null
            return entries.find {
                it.apiKey.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
            }
        }
    }
}