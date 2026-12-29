package com.example.stockflow.presentacion.producto.ProductosLista

import com.example.stockflow.domain.model.Categoria
import com.example.stockflow.domain.model.Producto

data class ProductosListaUiEstate(
    val productos: List<Producto> = emptyList(),
    val categorias: List<Categoria> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,

    //Paginacion
    val paginaActual: Int = 1,
    val totalPaginas: Int = 1,
    val totalItems: Int = 0,
    val finDeLista: Boolean = false,

    //Filtros

    val buscar: String = "",
    val categoriaId: String? = null,
    val stockBajo: Boolean = false,
    val activo: Boolean? = true,
)
