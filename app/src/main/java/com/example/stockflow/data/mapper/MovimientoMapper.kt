package com.example.stockflow.data.mapper

import com.example.stockflow.data.remote.dto.MovimientoDto.MovimientoResponseDto
import com.example.stockflow.data.remote.dto.PaginacionResponse
import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.Movimiento
import com.example.stockflow.domain.model.ResultadoPaginado
import com.example.stockflow.domain.model.TipoMovimiento

fun MovimientoResponseDto.toDomain(): Movimiento {
    return Movimiento(
        id = id,
        productoId = productoId,
        productoNombre = productoNombre ?: "Producto #${productoId.take(6)}",
        tipo = TipoMovimiento.fromApiKey(tipo),
        motivo = MotivoMovimiento.fromApiKey(motivo),
        cantidad = cantidad,
        stockAnterior = stockAnterior,
        stockResultante = stockResultante,
        fecha = fecha
    )
}

fun PaginacionResponse<MovimientoResponseDto>.toDomain(): ResultadoPaginado<Movimiento>{
    return ResultadoPaginado(
        items = items.map { it.toDomain() },
        paginaActual = pagina,
        tamPagina = tamPagina,
        totalItems = cantidadElem,
        totalPaginas = paginasTotales
    )
}