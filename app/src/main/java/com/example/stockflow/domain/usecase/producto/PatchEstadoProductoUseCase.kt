package com.example.stockflow.domain.usecase.producto

import com.example.stockflow.domain.repository.ProductoRepository

class PatchEstadoProductoUseCase(
    private val repository: ProductoRepository
) {
    suspend operator fun invoke(id: String): Result<Unit>{
        if(id.isBlank()){
            return Result.failure(IllegalArgumentException("El id producto es obligatorio"))
        }
        return repository.patchEstadoProducto(id)
    }
}