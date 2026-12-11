package com.example.mesago.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.mesago.data.model.Dish
import com.example.mesago.data.model.Tasty
import com.example.mesago.data.model.User
import com.example.mesago.data.model.UserRole
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tastys")
data class TastyRow(
    @PrimaryKey val id: Int,
    val nombre: String,
    val sigla: String,
    val ubicacion: String,
    val horario: String,
    val descripcion: String,
    val abierto: Boolean
) {
    fun toModel() = Tasty(id, nombre, sigla, ubicacion, horario, descripcion, abierto)
}

@Entity(
    tableName = "dishes",
    foreignKeys = [ForeignKey(TastyRow::class, ["id"], ["tastyId"])],
    indices = [Index("tastyId")]
)
data class DishRow(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val tastyId: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val disponible: Boolean,
    val photoUri: String?
) {
    fun toModel() = Dish(id, tastyId, nombre, descripcion, precio, disponible, photoUri)
}

@Entity(
    tableName = "accounts",
    foreignKeys = [ForeignKey(TastyRow::class, ["id"], ["tastyId"])],
    indices = [Index(value = ["correo"], unique = true), Index("tastyId")]
)
data class AccountRow(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val nombre: String,
    val correo: String,
    val role: String,
    val tastyId: Int?,
    val salt: ByteArray,
    val passwordHash: ByteArray
) {
    fun toModel() = User(id, nombre, correo, UserRole.valueOf(role), tastyId)
}

@Dao
interface MenuDao {
    @Query("SELECT * FROM tastys ORDER BY id")
    fun observeTastys(): Flow<List<TastyRow>>

    @Query("SELECT * FROM tastys WHERE id = :id")
    fun observeTasty(id: Int): Flow<TastyRow?>

    @Query("SELECT * FROM dishes WHERE tastyId = :tastyId ORDER BY id")
    fun observeDishes(tastyId: Int): Flow<List<DishRow>>

    @Query("SELECT * FROM dishes WHERE id = :id AND tastyId = :tastyId")
    fun findDish(id: Int, tastyId: Int): DishRow?

    @Insert
    fun insertDish(dish: DishRow): Long

    @Query("""
        UPDATE dishes SET nombre = :nombre, descripcion = :descripcion, precio = :precio,
            disponible = :disponible, photoUri = :photoUri WHERE id = :id AND tastyId = :tastyId
    """)
    fun updateDish(
        id: Int, tastyId: Int, nombre: String, descripcion: String, precio: Double, disponible: Boolean, photoUri: String?
    ): Int

    @Query("DELETE FROM dishes WHERE id = :id AND tastyId = :tastyId")
    fun deleteDish(id: Int, tastyId: Int): Int

    @Query("UPDATE dishes SET disponible = :disponible WHERE id = :id AND tastyId = :tastyId")
    fun setAvailability(id: Int, tastyId: Int, disponible: Boolean): Int
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE correo = :email")
    fun find(email: String): AccountRow?

    @Insert
    fun insert(account: AccountRow): Long

    @Query("UPDATE accounts SET nombre = :name WHERE id = :id")
    fun updateName(id: Int, name: String): Int
}

@Database(
    entities = [TastyRow::class, DishRow::class, AccountRow::class, MenuNotice::class],
    version = 3,
    exportSchema = false
)
abstract class MesaGoDatabase : RoomDatabase() {
    abstract fun menu(): MenuDao
    abstract fun accounts(): AccountDao
    abstract fun notices(): MenuNoticeDao
}
