package com.example.stockflow.data.remote.api.CategoriaApiService


import com.example.stockflow.data.remote.dto.CategoriaDto.CategoriaResponse
import com.example.stockflow.data.remote.dto.CategoriaDto.CrearCategoriaDto
import com.example.stockflow.data.remote.dto.CategoriaDto.ModificarCategoriaDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CategoriaApiService {

    @GET("categorias")
    suspend fun getCategorias(@Query("activo") activo: Boolean? = null)
        : List<CategoriaResponse>

    @GET("categorias/{id}")
    suspend fun getCategoriaById(@Path("id") id: String): Response<CategoriaResponse>

    @PUT("categorias/{id}")
    suspend fun updateCategoria(
        @Path("id") id: String,
        @Body request: ModificarCategoriaDto
    ): Response<Unit>

    @POST("categorias")
    suspend fun createCategoria(@Body request: CrearCategoriaDto): Response<Unit>

    @PATCH("categorias/{id}/estado")
    suspend fun patchEstadoCategoria(@Path("id") id: String): Response<Unit>
}