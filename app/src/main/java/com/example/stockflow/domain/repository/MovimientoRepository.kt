package com.example.stockflow.domain.repository

import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.Movimiento
import com.example.stockflow.domain.model.ResultadoPaginado
import com.example.stockflow.domain.model.TipoMovimiento

interface MovimientoRepository {

    suspend fun getMovimientos(
        paginaActual: Int = 1,
        tamPagina: Int = 10,
        productoId: String? = null,
        tipo: TipoMovimiento? = null,
        fechaDesde: String? = null,
        fechaHasta: String? = null
    ): Result<ResultadoPaginado<Movimiento>>


    suspend fun getMovimientoById(id: String): Result<Movimiento>

    suspend fun createMovimiento(
        productoId: String,
        tipo: TipoMovimiento,
        motivo: MotivoMovimiento,
        cantidad: Int
    ): Result<Unit>



}