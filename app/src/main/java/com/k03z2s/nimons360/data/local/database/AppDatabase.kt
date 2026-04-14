package com.k03z2s.nimons360.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.k03z2s.nimons360.data.local.dao.PinnedFamilyDao
import com.k03z2s.nimons360.data.local.entity.PinnedFamilyEntity
import android.content.Context


@Database(entities = [PinnedFamilyEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pinnedFamilyDao(): PinnedFamilyDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nimons_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}