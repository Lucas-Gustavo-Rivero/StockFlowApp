package com.example.stockflow

import android.app.Application
import com.example.stockflow.di.categoriaDomainModule
import com.example.stockflow.di.dataBaseModule
import com.example.stockflow.di.movimientoDomainModule
import com.example.stockflow.di.networkModule
import com.example.stockflow.di.productoDomainModule
import com.example.stockflow.di.repositoryModule
import com.example.stockflow.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MyApp: Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(level = Level.DEBUG)
            androidContext(this@MyApp)
            modules(
                networkModule,
                dataBaseModule,
                repositoryModule,
                categoriaDomainModule,
                viewModelModule,
                productoDomainModule,
                movimientoDomainModule
            )
        }
    }
}