
package com.example.zd2_v6_melekhova.presentation

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val duration: Int
)

@Dao
interface ActivityDao {

    @Insert
    fun addActivity(activity: ActivityEntity)

    @Query("SELECT * FROM activities")
    fun getActivities(): List<ActivityEntity>

    @Query("DELETE FROM activities WHERE id = :id")
    fun deleteActivity(id: Int)
}

@Database(
    entities = [ActivityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DatabaseHelper : RoomDatabase() {

    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile
        private var INSTANCE: DatabaseHelper? = null

        fun getDatabase(context: Context): DatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseHelper::class.java,
                    "RelaxRoomDatabase"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
