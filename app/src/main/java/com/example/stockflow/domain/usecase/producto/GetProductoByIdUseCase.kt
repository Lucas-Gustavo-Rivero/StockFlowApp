package com.example.stockflow.domain.usecase.producto

import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.repository.ProductoRepository

class GetProductoByIdUseCase(
    private val repository: ProductoRepository
) {
    suspend operator fun invoke(id: String): Result<Producto>{
        if(id.isBlank()){
            return Result.failure(IllegalArgumentException("El id del producto es obligatorio"))
        }
        return repository.getProductoById(id)
    }
}