package com.example.mesago

import android.content.Context
import android.content.ContextWrapper
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mesago.data.local.AccountRow
import com.example.mesago.data.local.InitialCatalog
import com.example.mesago.data.local.MesaGoDatabase
import com.example.mesago.data.local.migration2To3
import com.example.mesago.data.model.Dish
import com.example.mesago.data.model.UserRole
import com.example.mesago.data.repository.PreferencesRepository
import com.example.mesago.data.repository.RoomDishRepository
import com.example.mesago.data.repository.RoomUserRepository
import java.io.File
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPersistenceTest {
    @Test
    fun accountsAndDishChangesSurviveReopeningAndWritesRequireTheAssignedManager() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "mesago-test-${UUID.randomUUID()}.db"
        val preferencesDir = File(context.cacheDir, databaseName)
        val isolatedContext = object : ContextWrapper(context) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = preferencesDir
        }
        val preferences = PreferencesRepository(isolatedContext)
        val password = "Test-only-passphrase-42!"
        val studentEmail = "student@example.test"
        val managerEmail = "manager@example.test"
        val dish = Dish(0, 1, "Plato de prueba", "Descripción", 3.25, true, "content://test/photo")

        fun openDatabase() = Room.databaseBuilder(context, MesaGoDatabase::class.java, databaseName)
            .addMigrations(InitialCatalog.migration1To2, migration2To3)
            .addCallback(InitialCatalog)
            .build()

        suspend fun withDatabase(action: suspend (MesaGoDatabase) -> Unit) {
            val database = openDatabase()
            try {
                action(database)
            } finally {
                database.close()
            }
        }

        try {
            // Emulate the v2 schema with its original account and catalog data.
            withDatabase { database ->
                assertEquals(4, database.menu().observeTastys().first().size)
            }
            SQLiteDatabase.openDatabase(context.getDatabasePath(databaseName).path, null,
                SQLiteDatabase.OPEN_READWRITE).use { sqlite ->
                sqlite.execSQL("DROP TABLE menu_notices")
                sqlite.version = 2
            }

            var dishId = 0
            withDatabase { database ->
                val accounts = database.accounts()
                assertEquals(listOf(1, 2, 3, 4), database.menu().observeTastys().first().map { it.id })
                val fourthManager = withContext(Dispatchers.IO) { accounts.find("tasty4@mesago.test") }
                assertEquals(4, fourthManager?.tastyId)
                val users = RoomUserRepository(accounts, preferences)
                val dishes = RoomDishRepository(database, users, preferences)

                val student = users.register("Test", studentEmail, password).getOrThrow()
                assertEquals(UserRole.STUDENT, student.rol)
                assertTrue(users.updateProfileName(student.id + 1, "Otro nombre").isFailure)
                assertTrue(users.updateProfileName(student.id, " ").isFailure)
                users.updateProfileName(student.id, " Nombre actualizado ").getOrThrow()
                assertEquals("Nombre actualizado", users.getCurrentUser().first()?.nombre)
                assertTrue(users.register("Duplicado", studentEmail.uppercase(), password).isFailure)
                assertTrue(dishes.addDish(dish).isFailure)
                users.logout()

                val salt = ByteArray(16) { it.toByte() }
                val spec = PBEKeySpec(password.toCharArray(), salt, 600_000, 256)
                try {
                    withContext(Dispatchers.IO) {
                        val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                            .generateSecret(spec).encoded
                        accounts.insert(AccountRow(0, "Manager", managerEmail, "MANAGER", 1, salt, hash))
                    }
                } finally {
                    spec.clearPassword()
                }

                assertEquals(1, users.login(managerEmail, password).getOrThrow().tastyId)
                assertTrue(dishes.addDish(dish.copy(tastyId = 2)).isFailure)
                val otherTasty = dishes.getDishesByTasty(2).first().first()
                assertTrue(dishes.deleteDish(otherTasty.id).isFailure)
                dishes.addDish(dish).getOrThrow()
                val inserted = dishes.getDishesByTasty(1).first().single { it.nombre == dish.nombre }
                dishId = inserted.id
                dishes.updateDish(inserted.copy(precio = 4.0)).getOrThrow()
                dishes.setDishAvailability(dishId, false).getOrThrow()
                dishes.setDishAvailability(dishId, false).getOrThrow()
                dishes.updateDish(inserted.copy(precio = 4.0, disponible = false)).getOrThrow()
                preferences.setNotifications(false)
                dishes.setDishAvailability(dishId, true).getOrThrow()
                dishes.setDishAvailability(dishId, false).getOrThrow()
                preferences.setNotifications(true)
                assertTrue(database.notices().observe(2).first().isEmpty())
                val notices = database.notices().observe(1).first()
                assertEquals(listOf("Agotado", "Plato actualizado", "Agregado al menú"), notices.map { it.action })
                val managerId = requireNotNull(users.getCurrentUser().first()).id
                preferences.markNoticesRead(managerId, notices.first().id)
                assertEquals(notices.first().id, preferences.readNoticeThrough(managerId).first())
            }

            withDatabase { database ->
                val users = RoomUserRepository(database.accounts(), preferences)
                val dishes = RoomDishRepository(database, users, preferences)
                users.restoreSession()
                assertEquals(managerEmail, users.getCurrentUser().first()?.correo)
                val saved = dishes.getDishesByTasty(1).first().single { it.id == dishId }
                assertEquals(4.0, saved.precio, 0.0)
                assertFalse(saved.disponible)
                assertEquals(dish.photoUri, saved.photoUri)
                assertEquals(3, database.notices().observe(1).first().size)
                dishes.deleteDish(dishId).getOrThrow()
                assertEquals("Retirado del menú", database.notices().observe(1).first().first().action)
                users.logout()
                assertTrue(users.login(studentEmail, "incorrecta").isFailure)
                val student = users.login(studentEmail, password).getOrThrow()
                assertEquals(UserRole.STUDENT, student.rol)
                assertEquals("Nombre actualizado", student.nombre)
                users.logout()
            }

            withDatabase { database ->
                val dishes = database.menu().observeDishes(1).first()
                assertFalse(dishes.any { it.id == dishId })
            }
        } finally {
            preferences.saveSession(null)
            context.deleteDatabase(databaseName)
            preferencesDir.deleteRecursively()
        }
    }
}
