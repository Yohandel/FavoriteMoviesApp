package com.cuevas.favoritemoviesapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cuevas.favoritemoviesapp.data.local.dao.PeliculaDao
import com.cuevas.favoritemoviesapp.data.local.entity.PeliculaEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PeliculaEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun peliculaDao(): PeliculaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Lab 7: Migración manual de esquema de versión 1 a versión 2 (agregando la columna esFavorita)
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE peliculas ADD COLUMN esFavorita INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "peliculas_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    prepararDatosIniciales(getInstance(context).peliculaDao())
                }
            }

            private suspend fun prepararDatosIniciales(dao: PeliculaDao) {
                if (dao.contar() == 0) {
                    val peliculasIniciales = listOf(
                        PeliculaEntity(
                            id = 1,
                            nombre = "Batman: The Dark Knight",
                            descripcion = "Batman, el teniente Jim Gordon y el fiscal de distrito Harvey Dent forman una alianza para destruir el crimen organizado en Gotham City. Sus planes se derrumban con la llegada del Joker, un psicópata anarquista que desata el caos, pone a prueba los límites morales del héroe y corrompe a Dent",
                            imagenUrl = "https://www.themoviedb.org/t/p/w1280/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
                            esFavorita = true
                        ),
                        PeliculaEntity(
                            id = 2,
                            nombre = "Midsommar",
                            descripcion = "Varios amigos viajan a Suecia para estudiar, como antropólogos, un festival de verano que se celebra cada noventa años en el remoto pueblo natal de uno de ellos. Lo que comienza como unas vacaciones de ensueño en un lugar donde nunca se pone el sol, se transforma gradualmente en una oscura pesadilla cuando los misteriosos habitantes los invitan a participar en sus inquietantes actividades festivas.",
                            imagenUrl = "https://www.themoviedb.org/t/p/w1280/7LEI8ulZzO5gy9Ww2NVCrKmHeDZ.jpg",
                            esFavorita = false
                        ),
                        PeliculaEntity(
                            id = 3,
                            nombre = "Kimi no na wa (Your Name)",
                            descripcion = "Mitsuha y Taki, estudiantes de secundaria, son completos desconocidos que viven vidas separadas. Pero una noche, de repente, intercambian cuerpos. Mitsuha despierta en el cuerpo de Taki, y él en el de ella. Este extraño suceso se repite de forma aleatoria, y ambos deben adaptar sus vidas a la convivencia.",
                            imagenUrl = "https://www.themoviedb.org/t/p/w1280/vfJFJPepRKapMd5G2ro7klIRysq.jpg",
                            esFavorita = true
                        )
                    )
                    dao.insertarTodas(peliculasIniciales)
                }
            }
        }
    }
}
