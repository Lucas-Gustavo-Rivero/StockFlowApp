package com.example.stockflow.presentacion.categoria.categoriaLista

sealed class CategoriasUiEvent{

    sealed class Navigate{
        data class Detail(val id: String): CategoriasUiEvent()
        data object Create: CategoriasUiEvent()
    }
    data class onFilterChanged(val activo: Boolean?): CategoriasUiEvent()
}