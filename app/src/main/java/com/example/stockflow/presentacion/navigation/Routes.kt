package com.example.stockflow.presentacion.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MainTabs(val initialPage: Int = 0): NavKey

@Serializable
data object CategoriaLista: NavKey

@Serializable
data class CategoriaDetalle(val id: String): NavKey

@Serializable
data class CategoriaForm(val id: String?): NavKey

@Serializable
data object ProductoLista: NavKey

@Serializable
data class ProductoForm(val id: String?): NavKey

@Serializable
data class ProductoDetalle(val id: String): NavKey

@Serializable
data object MovimientoLista: NavKey

@Serializable
data class RegistrarMovimientoForm(val tipo: String, val productoId: String? = null): NavKey

@Serializable
data object ProductosStockBajo: NavKey

@Serializable
data object ProductosAgotados: NavKey