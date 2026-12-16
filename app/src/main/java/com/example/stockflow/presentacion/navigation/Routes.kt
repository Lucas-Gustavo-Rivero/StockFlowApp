package com.example.stockflow.presentacion.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object CategoriaLista: NavKey

@Serializable
data class CategoriaDetalle(val id: String): NavKey

@Serializable
data class CategoriaForm(val id: String?): NavKey