package com.example.stockflow.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.stockflow.data.local.dao.CategoriaDao
import com.example.stockflow.data.local.entity.CategoriaEntity
import com.example.stockflow.domain.model.Categoria

@Database(
    entities = [CategoriaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class StockFlowDatabase: RoomDatabase() {

    abstract fun categoriaDao(): CategoriaDao

    companion object{

        @Volatile
        private var INSTANCE: StockFlowDatabase? = null

        fun getDataBase(context: Context): StockFlowDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    StockFlowDatabase::class.java,
                    "BabyStock_DB"
                )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}