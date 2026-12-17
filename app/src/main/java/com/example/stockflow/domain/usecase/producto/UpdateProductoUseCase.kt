package com.example.stockflow.domain.usecase.producto

import com.example.stockflow.domain.repository.ProductoRepository

class UpdateProductoUseCase(
    private val repository: ProductoRepository
) {
    suspend operator fun invoke(id: String, nombre: String, descripcion: String?, marca: String?,
                                codigoBarra: String, precio: Double, stockMinimo: Int,
                                categoriaId: String): Result<Unit> {
        validarCampos(
            id,
            nombre,
            descripcion,
            marca,
            codigoBarra,
            precio,
            stockMinimo,
            categoriaId
        )?.let {err ->
            return Result.failure(exception = err)
        }

        return repository.updateProducto(
            id.trim(),
            nombre.trim(),
            descripcion?.trim(),
            marca?.trim(),
            codigoBarra.trim(),
            precio,
            stockMinimo,
            categoriaId.trim()
        )
    }

    private fun validarCampos(
        id: String,
        nombre: String,
        descripcion: String?,
        marca: String?,
        codigoBarra: String,
        precio: Double,
        stockMinimo: Int,
        categoriaId: String
    ): Exception?{
        if (id.isBlank()) return IllegalArgumentException("El id del producto es obligatorio")
        if (nombre.isBlank()) return IllegalArgumentException("El nombre del producto es obligatorio")
        if (nombre.trim().length > 150) return IllegalArgumentException("El nombre no puede superar los 150 caracteres")
        if (descripcion != null && descripcion.trim().length > 500) return IllegalArgumentException("La descripción no puede superar los 500 caracteres")
        if (marca != null && marca.trim().length > 100) return IllegalArgumentException("La marca no puede superar los 100 caracteres")
        if (codigoBarra.isBlank()) return IllegalArgumentException("El código de barras es obligatorio")
        if (codigoBarra.trim().length > 50) return IllegalArgumentException("El código de barras no puede superar los 50 caracteres")
        if (precio <= 0) return IllegalArgumentException("El precio debe ser positivo")
        if (stockMinimo < 0) return IllegalArgumentException("El stock mínimo no puede ser negativo")
        if (categoriaId.isBlank()) return IllegalArgumentException("La categoría es obligatoria")
        return null
    }
}