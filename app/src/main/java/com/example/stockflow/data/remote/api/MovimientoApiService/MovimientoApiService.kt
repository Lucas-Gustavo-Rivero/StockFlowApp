package com.example.stockflow.data.remote.api.MovimientoApiService


import com.example.stockflow.data.remote.dto.MovimientoDto.CrearMovimientoDto
import com.example.stockflow.data.remote.dto.MovimientoDto.MovimientoResponseDto
import com.example.stockflow.data.remote.dto.PaginacionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MovimientoApiService {

    @GET("movimientos")
    suspend fun obtenerMovimientos(
        @Query(value = "pagina") pagina: Int,
        @Query(value = "tamPagina") tamPagina: Int,
        @Query(value = "productoId") productoId: String?,
        @Query(value = "tipo") tipo: String?,
        @Query(value = "fechaDesde") fechaDesde: String?,
        @Query(value = "fechaHasta") fechaHasta: String?
        )
    : PaginacionResponse<MovimientoResponseDto>

    @GET("movimientos/{id}")
    suspend fun obtenerMovimientoById(@Path("id") id: String) : Response<MovimientoResponseDto>

    @POST("movimientos")
    suspend fun registrarMovimiento(@Body request: CrearMovimientoDto): Response<Unit>



}