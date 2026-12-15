package com.lafzai.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lafzai.app.data.local.dao.DictionaryDao
import com.lafzai.app.data.local.entity.FavouriteWordEntity
import com.lafzai.app.data.local.entity.SearchHistoryEntity
import com.lafzai.app.data.local.entity.WordEntity
import com.lafzai.app.data.local.entity.WordSenseEntity

@Database(
    entities = [
        WordEntity::class,
        WordSenseEntity::class,
        SearchHistoryEntity::class,
        FavouriteWordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LafzDatabase : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao

    companion object {
        @Volatile
        private var INSTANCE: LafzDatabase? = null

        fun getInstance(context: Context): LafzDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LafzDatabase::class.java,
                    "lafz_dictionary.db"
                )
                    .createFromAsset("lafz_seed.db")
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
