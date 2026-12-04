package com.cuevas.favoritemoviesapp.data.repository

import android.content.Context
import com.cuevas.favoritemoviesapp.data.local.dao.PeliculaDao
import com.cuevas.favoritemoviesapp.data.local.database.AppDatabase
import com.cuevas.favoritemoviesapp.data.local.datastore.PreferenciasDataStore
import com.cuevas.favoritemoviesapp.data.local.entity.PeliculaEntity
import com.cuevas.favoritemoviesapp.data.local.entity.toDomainModel
import com.cuevas.favoritemoviesapp.domain.model.Pelicula
import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking

object PeliculaRepositoryImpl : PeliculaRepository {

    private var peliculaDao: PeliculaDao? = null
    private var preferenciasDataStore: PreferenciasDataStore? = null

    // Lab 6: Evento one-time con Channel para confirmaciones ("elemento guardado", "elemento eliminado")
    private val canalEventosConfirmacion = Channel<String>(Channel.BUFFERED)

    // Lista fallback en memoria en caso de que se use en pruebas sin contexto de Android
    private val listaInMemory = mutableListOf(
        Pelicula(
            id = 1,
            nombre = "Batman: The Dark Knight ",
            descripcion = "Batman, el teniente Jim Gordon y el fiscal de distrito Harvey Dent forman una alianza para destruir el crimen organizado en Gotham City. Sus plans se derrumban con la llegada del Joker...",
            imagenUrl = "https://www.themoviedb.org/t/p/w1280/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
            esFavorita = true
        ),
        Pelicula(
            id = 2,
            nombre = "Midsommar",
            descripcion = "Varios amigos viajan a Suecia para estudiar, como antropólogos, un festival de verano...",
            imagenUrl = "https://www.themoviedb.org/t/p/w1280/7LEI8ulZzO5gy9Ww2NVCrKmHeDZ.jpg",
            esFavorita = false
        ),
        Pelicula(
            id = 3,
            nombre = "Kimi no na wa (Your Name)",
            descripcion = "Mitsuha y Taki, estudiantes de secundaria, son completos desconocidos que viven vidas separadas...",
            imagenUrl = "https://www.themoviedb.org/t/p/w1280/vfJFJPepRKapMd5G2ro7klIRysq.jpg",
            esFavorita = true
        )
    )

    fun init(context: Context) {
        val db = AppDatabase.getInstance(context)
        peliculaDao = db.peliculaDao()
        preferenciasDataStore = PreferenciasDataStore.getInstance(context)
    }

    override val listaPeliculas: List<Pelicula>
        get() {
            val dao = peliculaDao
            return if (dao != null) {
                runBlocking(Dispatchers.IO) {
                    dao.obtenerTodas().first().map { it.toDomainModel() }
                }
            } else {
                listaInMemory
            }
        }

    override fun obtenerTodas(): Flow<List<Pelicula>> {
        val dao = peliculaDao
        return if (dao != null) {
            dao.obtenerTodas().map { entities ->
                entities.map { it.toDomainModel() }
            }
        } else {
            flow { emit(listaInMemory) }
        }
    }

    override suspend fun obtenerPorId(id: Int): Pelicula? {
        val dao = peliculaDao
        return if (dao != null) {
            dao.obtenerPorId(id)?.toDomainModel()
        } else {
            listaInMemory.find { it.id == id }
        }
    }

    override suspend fun agregar(nombre: String, descripcion: String, imagenUrl: String) {
        val dao = peliculaDao
        if (dao != null) {
            val entity = PeliculaEntity(
                nombre = nombre,
                descripcion = descripcion,
                imagenUrl = imagenUrl,
                esFavorita = false
            )
            dao.insertar(entity)
        } else {
            val nuevoId = (listaInMemory.maxOfOrNull { it.id } ?: 0) + 1
            listaInMemory.add(Pelicula(nuevoId, nombre, descripcion, imagenUrl))
        }
        // Lab 6: Emitir evento de confirmación vía Channel
        canalEventosConfirmacion.send("Película '$nombre' guardada correctamente.")
    }

    override suspend fun actualizar(id: Int, nombre: String, descripcion: String, imagenUrl: String) {
        val dao = peliculaDao
        if (dao != null) {
            val actual = dao.obtenerPorId(id)
            val entity = PeliculaEntity(
                id = id,
                nombre = nombre,
                descripcion = descripcion,
                imagenUrl = imagenUrl,
                esFavorita = actual?.esFavorita ?: false
            )
            dao.actualizar(entity)
        } else {
            val index = listaInMemory.indexOfFirst { it.id == id }
            if (index != -1) {
                listaInMemory[index] = Pelicula(id, nombre, descripcion, imagenUrl)
            }
        }
        // Lab 6: Emitir evento de confirmación vía Channel
        canalEventosConfirmacion.send("Película '$nombre' actualizada correctamente.")
    }

    override suspend fun eliminar(id: Int) {
        val dao = peliculaDao
        val peliculaAEliminar = obtenerPorId(id)
        if (dao != null) {
            dao.eliminarPorId(id)
        } else {
            listaInMemory.removeAll { it.id == id }
        }
        // Lab 6: Emitir evento de confirmación vía Channel
        canalEventosConfirmacion.send("Película '${peliculaAEliminar?.nombre ?: id}' eliminada.")
    }

    override fun obtenerEventosConfirmacion(): Flow<String> {
        return canalEventosConfirmacion.receiveAsFlow()
    }

    override fun obtenerModoOscuro(): Flow<Boolean> {
        return preferenciasDataStore?.modoOscuroFlow ?: flow { emit(false) }
    }

    override suspend fun guardarModoOscuro(activo: Boolean) {
        preferenciasDataStore?.guardarModoOscuro(activo)
    }

    // FUENTES SIMULADAS EN FLOW (Lab 4)
    override fun obtenerFlujoPrecios(): Flow<Map<Int, Double>> = flow {
        delay(300)
        val mapaPrecios = mapOf(
            1 to 3.99,
            2 to 4.99,
            3 to 2.99
        )
        emit(mapaPrecios)
    }

    override fun obtenerFlujoDisponibilidad(): Flow<Map<Int, Boolean>> = flow {
        delay(500)
        val mapaDisponibilidad = mapOf(
            1 to true,
            2 to true,
            3 to false
        )
        emit(mapaDisponibilidad)
    }
}
