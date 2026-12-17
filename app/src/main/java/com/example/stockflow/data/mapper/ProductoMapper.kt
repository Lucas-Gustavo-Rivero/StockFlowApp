package com.example.stockflow.data.mapper

import com.example.stockflow.data.remote.dto.PaginacionResponse
import com.example.stockflow.data.remote.dto.ProductoDto.CrearProductoDto
import com.example.stockflow.data.remote.dto.ProductoDto.ProductoResponseDto
import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.model.ResultadoPaginado

fun ProductoResponseDto.toDomain(): Producto{
    return Producto(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        marca = marca,
        codigoBarra = codigoBarra,
        precio = precio,
        stockActual = stockActual,
        stockMinimo = stockMinimo,
        categoriaId = categoriaId,
        activo = activo,
    )
}

fun PaginacionResponse<ProductoResponseDto>.toDomain(): ResultadoPaginado<Producto>{
    return ResultadoPaginado(
        items = items.map { it.toDomain() },
        paginaActual = pagina,
        tamPagina = tamPagina,
        totalItems = cantidadElem,
        totalPaginas = paginasTotales
    )
}

