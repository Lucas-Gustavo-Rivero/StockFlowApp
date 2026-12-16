package com.example.stockflow.presentacion.categoria.categoriaDetalle

sealed class CategoriaDetalleUiEvent {

    sealed class Navigate{
        data object OnBackChanged: CategoriaDetalleUiEvent()
        data object OnModifyChanged: CategoriaDetalleUiEvent()
    }

    data class OnToggleStatus(val id: String): CategoriaDetalleUiEvent()
}