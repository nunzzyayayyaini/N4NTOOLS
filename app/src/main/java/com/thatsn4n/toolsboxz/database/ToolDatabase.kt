package com.thatsn4n.toolsboxz.database
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Entity(tableName = "notes") data class NoteEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String, val updatedAt: Long)
@Dao interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC") fun observe(): Flow<List<NoteEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(note: NoteEntity): Long
    @Delete suspend fun delete(note: NoteEntity)
}
@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class ToolDatabase : RoomDatabase() {
    abstract fun notes(): NoteDao
    companion object {
        @Volatile private var instance: ToolDatabase? = null
        fun get(context: Context): ToolDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ToolDatabase::class.java, "tools.db").build().also { instance = it }
        }
    }
}
