package com.example.stockflow.di

import com.example.stockflow.data.local.dao.CategoriaDao
import com.example.stockflow.data.local.database.StockFlowDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataBaseModule = module{

    single{
        StockFlowDatabase.getDataBase(androidContext())
    }

    single<CategoriaDao>{
        get<StockFlowDatabase>().categoriaDao()
    }
}