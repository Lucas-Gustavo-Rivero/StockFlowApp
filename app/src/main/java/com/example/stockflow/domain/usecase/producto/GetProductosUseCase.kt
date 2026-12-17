package com.example.stockflow.domain.usecase.producto

import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.model.ResultadoPaginado
import com.example.stockflow.domain.repository.ProductoRepository

class GetProductosUseCase(
    private val repository: ProductoRepository
) {
    suspend operator fun invoke(paginaActual: Int = 1, tamPagina: Int = 10, buscar: String?,
                                categoriaId: String?, stockBajo: Boolean?,
                                activo: Boolean?): Result<ResultadoPaginado<Producto>>
        = repository.getProductos(paginaActual, tamPagina, buscar, categoriaId, stockBajo, activo)
}