package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookmarkOpportunity::class,
        CouncilRegistration::class,
        PeacePledge::class,
        ConstructiveIdea::class,
        NewsArticle::class
    ],
    version = 2,
    exportSchema = false
)
abstract class YouthCouncilDatabase : RoomDatabase() {

    abstract fun youthCouncilDao(): YouthCouncilDao

    companion object {
        @Volatile
        private var INSTANCE: YouthCouncilDatabase? = null

        fun getDatabase(context: Context): YouthCouncilDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    YouthCouncilDatabase::class.java,
                    "youth_council_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
