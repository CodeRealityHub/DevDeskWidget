package com.devdesk.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DevDeskDao {
    @Query("SELECT * FROM commands ORDER BY favorite DESC, createdAt DESC")
    fun observeCommands(): Flow<List<CommandEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommand(item: CommandEntity)

    @Update
    suspend fun updateCommand(item: CommandEntity)

    @Delete
    suspend fun deleteCommand(item: CommandEntity)

    @Query("SELECT * FROM projects ORDER BY name COLLATE NOCASE")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(item: ProjectEntity)

    @Update
    suspend fun updateProject(item: ProjectEntity)

    @Delete
    suspend fun deleteProject(item: ProjectEntity)

    @Query("SELECT * FROM snippets ORDER BY title COLLATE NOCASE")
    fun observeSnippets(): Flow<List<SnippetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnippet(item: SnippetEntity)

    @Update
    suspend fun updateSnippet(item: SnippetEntity)

    @Delete
    suspend fun deleteSnippet(item: SnippetEntity)
}

@Database(
    entities = [CommandEntity::class, ProjectEntity::class, SnippetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): DevDeskDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "devdesk.db"
                ).build().also { INSTANCE = it }
            }
    }
}
