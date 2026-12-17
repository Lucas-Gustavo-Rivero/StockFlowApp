package com.example.stockflow.di

import com.example.stockflow.data.remote.api.CategoriaApiService.CategoriaApiService
import com.example.stockflow.data.remote.api.ProductoApiService.ProductoApiService
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "http://192.168.1.4:5211/api/"

val networkModule = module{

    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single {
        get<Retrofit>().create(CategoriaApiService::class.java)
    }

    single {
        get<Retrofit>().create(ProductoApiService::class.java)
    }
}