package com.example.stockflow.presentacion.categoria.CategoriaForm

sealed class CategoriaFormEvent{
    data class OnNombreChanged(val nombre: String): CategoriaFormEvent()
    data class OnDescripcionChanged(val descripcion: String?): CategoriaFormEvent()
    data object OnSubmit: CategoriaFormEvent()
}
