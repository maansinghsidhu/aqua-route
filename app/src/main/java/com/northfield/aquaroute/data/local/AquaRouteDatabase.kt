package com.northfield.aquaroute.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PoolStopEntity::class,
        WaterLogEntity::class,
        RouteTemplateEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AquaRouteDatabase : RoomDatabase() {
    abstract fun aquaRouteDao(): AquaRouteDao

    companion object {
        @Volatile
        private var instance: AquaRouteDatabase? = null

        fun getInstance(context: Context): AquaRouteDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AquaRouteDatabase::class.java,
                    "aquaroute.db",
                ).build().also { instance = it }
            }
    }
}
