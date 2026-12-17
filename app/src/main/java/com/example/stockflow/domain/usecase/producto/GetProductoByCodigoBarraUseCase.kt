package com.example.stockflow.domain.usecase.producto

import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.repository.ProductoRepository

class GetProductoByCodigoBarraUseCase(
    private val repository: ProductoRepository
) {
    suspend operator fun invoke(codigoBarra: String): Result<Producto>{
        if(codigoBarra.isBlank()){
            return Result.failure(IllegalArgumentException("El codigo de barras es obligatorio"))
        }
        return repository.getProductoByCodigoBarra(codigoBarra)
    }
}