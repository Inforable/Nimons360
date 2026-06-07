package com.k03z2s.nimons360.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.k03z2s.nimons360.data.local.dao.FavoriteLocationDao
import com.k03z2s.nimons360.data.local.dao.PinnedFamilyDao
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity
import com.k03z2s.nimons360.data.local.entity.LocationPhotoEntity
import com.k03z2s.nimons360.data.local.entity.PinnedFamilyEntity
import com.k03z2s.nimons360.data.local.dao.LocationHistoryDao
import com.k03z2s.nimons360.data.local.entity.LocationHistoryEntity


@Database(
    entities = [
        PinnedFamilyEntity::class,
        FavoriteLocationEntity::class,
        LocationPhotoEntity::class,
        LocationHistoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pinnedFamilyDao(): PinnedFamilyDao
    abstract fun favoriteLocationDao(): FavoriteLocationDao
    abstract fun locationHistoryDao(): LocationHistoryDao

    companion object {
        @Volatile 
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nimons_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}