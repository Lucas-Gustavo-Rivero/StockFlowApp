package com.example.stockflow.domain.usecase.producto

import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.repository.ProductoRepository

class GetProductosAgotadosUseCase(
    private val repository: ProductoRepository
) {
    suspend operator fun invoke(): Result<List<Producto>>
        = repository.getProductosAgotados()
}