package com.example.mesago.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "menu_notices")
data class MenuNotice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tastyId: Int,
    val dishName: String,
    val action: String
)

@Dao
interface MenuNoticeDao {
    @Insert
    fun insert(notice: MenuNotice)

    @Query("SELECT * FROM menu_notices WHERE :tastyId IS NULL OR tastyId = :tastyId ORDER BY id DESC LIMIT 100")
    fun observe(tastyId: Int?): Flow<List<MenuNotice>>
}

internal val migration2To3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE menu_notices (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "tastyId INTEGER NOT NULL, dishName TEXT NOT NULL, action TEXT NOT NULL)"
        )
    }
}
