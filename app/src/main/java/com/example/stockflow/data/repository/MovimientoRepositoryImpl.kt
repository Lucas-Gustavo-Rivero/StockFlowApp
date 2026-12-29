package com.example.stockflow.data.repository

import android.util.Log
import com.example.stockflow.data.mapper.toDomain
import com.example.stockflow.data.remote.api.MovimientoApiService.MovimientoApiService
import com.example.stockflow.data.remote.dto.MovimientoDto.CrearMovimientoDto
import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.Movimiento
import com.example.stockflow.domain.model.ResultadoPaginado
import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.domain.repository.MovimientoRepository

class MovimientoRepositoryImpl(
    private val api: MovimientoApiService
): MovimientoRepository {
    override suspend fun getMovimientos(
        paginaActual: Int,
        tamPagina: Int,
        productoId: String?,
        tipo: TipoMovimiento?,
        fechaDesde: String?,
        fechaHasta: String?
    ): Result<ResultadoPaginado<Movimiento>> {

        return try {

            val response = api.obtenerMovimientos(paginaActual, tamPagina, productoId, tipo?.apiKey, fechaDesde, fechaHasta)
            Result.success(response.toDomain())

        }catch (e: Exception){
            Log.e("MovimientoRepository", "Error al obtener movimientos", e)
            Result.failure(exception = e)
        }
    }

    override suspend fun getMovimientoById(id: String): Result<Movimiento> {
        return try {
            val response = api.obtenerMovimientoById(id)
            if(response.isSuccessful && response.body() != null){
                Result.success(response.body()!!.toDomain())
            }else{
                val err = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun createMovimiento(
        productoId: String,
        tipo: TipoMovimiento,
        motivo: MotivoMovimiento,
        cantidad: Int
    ): Result<Unit> {
        return try {

            val request = CrearMovimientoDto(
                productoId = productoId,
                tipo = tipo.apiKey,
                motivo = motivo.apiKey,
                cantidad = cantidad
            )

            val response = api.registrarMovimiento(request)

            if(response.isSuccessful){
                Result.success(Unit)
            }else{
                val err = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }
}