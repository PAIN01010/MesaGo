package com.example.mesago.data.local

import android.util.Base64
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mesago.data.model.Dish
import com.example.mesago.data.model.Tasty

internal object InitialCatalog : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        for (tasty in tastys) {
            db.execSQL(
                "INSERT INTO tastys (id, nombre, sigla, ubicacion, horario, descripcion, abierto) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any?>(tasty.id, tasty.nombre, tasty.sigla, tasty.ubicacion, tasty.horario,
                    tasty.descripcion, if (tasty.abierto) 1 else 0)
            )
        }
        for (dish in dishes) {
            db.execSQL(
                "INSERT INTO dishes (id, tastyId, nombre, descripcion, precio, disponible) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any?>(dish.id, dish.tastyId, dish.nombre, dish.descripcion, dish.precio,
                    if (dish.disponible) 1 else 0)
            )
        }
        // Compatibility with existing local demo accounts. These are public demo identities.
        addDemo(db, 1, "Estudiante Demo", "estudiante@live.uleam.edu.ec",
            "STUDENT", null, "f0GGKRV3tYBAVIX7b4S6og==",
            "NdkP9cfg6J9Enp+aSt+Y1zJTNs0WuRv2BrpGOzhxKAU=")
        addDemo(db, 2, "Encargado Tasty Central", "central@uleam.edu.ec",
            "MANAGER", 1, "pHafZfR4iVK/4JD1ex8QrQ==",
            "5F3w9M5rgfiNEmqShfBkjw56ojJH8bFEbJi359chtqY=")
        addDemo(db, 3, "Encargado Tasty Ingeniería", "ingenieria@uleam.edu.ec",
            "MANAGER", 2, "3BFkjYHgw/K8ZhVOPaehLg==",
            "cuqlVamswwF9BilkFcySk8qRlfl5gSpqoLMn2DjTY0E=")
        addDemo(db, 4, "Encargado Tasty Salud", "salud@uleam.edu.ec",
            "MANAGER", 3, "LdMntAahrgG3sEUKZehwoQ==",
            "u/GYkKeIY0KVsO8wr0anonU6my5UPHeSFtIx8L32/AM=")
    }

    private fun addDemo(
        db: SupportSQLiteDatabase, id: Int, name: String, email: String,
        role: String, tastyId: Int?, salt: String, hash: String
    ) {
        db.execSQL(
            "INSERT INTO accounts (id, nombre, correo, role, tastyId, salt, passwordHash) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(id, name, email, role, tastyId,
                Base64.decode(salt, Base64.DEFAULT), Base64.decode(hash, Base64.DEFAULT))
        )
    }

    private val tastys = listOf(
            Tasty(
                id = 1,
                nombre = "Tasty Central",
                sigla = "TC",
                ubicacion = "Edificio Central",
                horario = "07:00 - 15:00",
                descripcion = "Desayunos, almuerzos y bebidas",
                abierto = true
            ),
            Tasty(
                id = 2,
                nombre = "Tasty Ingeniería",
                sigla = "TI",
                ubicacion = "Facultad de Ingeniería",
                horario = "07:00 - 14:30",
                descripcion = "Comida rápida, almuerzos y snacks",
                abierto = true
            ),
            Tasty(
                id = 3,
                nombre = "Tasty Ciencias de la Salud",
                sigla = "TS",
                ubicacion = "Facultad de Ciencias de la Salud",
                horario = "07:30 - 14:00",
                descripcion = "Desayunos, almuerzos y bebidas",
                abierto = false
            )
        )

    private val dishes = listOf(
            Dish(
                id = 1,
                tastyId = 1,
                nombre = "Desayuno tradicional",
                descripcion = "Bolón, huevo y café.",
                precio = 2.50,
                disponible = true
            ),
            Dish(
                id = 2,
                tastyId = 1,
                nombre = "Almuerzo del día",
                descripcion = "Sopa, plato fuerte y bebida.",
                precio = 3.50,
                disponible = true
            ),
            Dish(
                id = 3,
                tastyId = 1,
                nombre = "Sándwich mixto",
                descripcion = "Jamón, queso y vegetales.",
                precio = 2.00,
                disponible = false
            ),
            Dish(
                id = 4,
                tastyId = 2,
                nombre = "Hamburguesa universitaria",
                descripcion = "Carne, queso, vegetales y papas.",
                precio = 3.00,
                disponible = true
            ),
            Dish(
                id = 5,
                tastyId = 2,
                nombre = "Combo de pollo",
                descripcion = "Pollo, arroz, ensalada y bebida.",
                precio = 3.75,
                disponible = true
            ),
            Dish(
                id = 6,
                tastyId = 2,
                nombre = "Empanada de queso",
                descripcion = "Empanada horneada rellena de queso.",
                precio = 1.25,
                disponible = true
            ),
            Dish(
                id = 7,
                tastyId = 3,
                nombre = "Ensalada completa",
                descripcion = "Vegetales frescos, pollo y aderezo.",
                precio = 3.25,
                disponible = false
            ),
            Dish(
                id = 8,
                tastyId = 3,
                nombre = "Yogur con frutas",
                descripcion = "Yogur natural con frutas y granola.",
                precio = 2.25,
                disponible = false
            )
        )
}
