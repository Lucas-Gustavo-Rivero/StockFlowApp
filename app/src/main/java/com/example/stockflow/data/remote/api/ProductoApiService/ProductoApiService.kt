package com.example.stockflow.data.remote.api.ProductoApiService

import com.example.stockflow.data.remote.dto.PaginacionResponse
import com.example.stockflow.data.remote.dto.ProductoDto.CrearProductoDto
import com.example.stockflow.data.remote.dto.ProductoDto.ModificarProductoDto
import com.example.stockflow.data.remote.dto.ProductoDto.ProductoResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductoApiService {

    @GET("productos")
    suspend fun getProductos(
        @Query(value = "pagina") pagina: Int,
        @Query(value = "tamPagina") tamPagina: Int,
        @Query(value = "buscar") buscar: String?,
        @Query(value = "categoriaId") categoriaId: String?,
        @Query(value = "stockBajo") stockBajo: Boolean,
        @Query(value = "activo") activo: Boolean?
        ): PaginacionResponse<ProductoResponseDto>

    @GET("productos/{id}")
    suspend fun getProductoById(@Path("id") id: String): Response<ProductoResponseDto>

    @GET("productos/codigo-barras/{codigo}")
    suspend fun getProductoByCodigoBarra(@Path("codigo") codigo: String): Response<ProductoResponseDto>

    @GET("productos/stock-bajo")
    suspend fun getProductosConStockBajo(): List<ProductoResponseDto>

    @GET("productos/agotados")
    suspend fun getProductosAgotados(): List<ProductoResponseDto>

    @POST("productos")
    suspend fun crearProducto(@Body request: CrearProductoDto): Response<Unit>

    @PUT("productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: String, @Body request: ModificarProductoDto): Response<Unit>

    @PATCH("productos/{id}/estado")
    suspend fun cambiarEstadoProducto(@Path("id") id: String): Response<Unit>

}