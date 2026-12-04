package com.cuevas.favoritemoviesapp.domain.repository

import com.cuevas.favoritemoviesapp.domain.model.Pelicula
import kotlinx.coroutines.flow.Flow

interface PeliculaRepository {
    val listaPeliculas: List<Pelicula>
    fun obtenerTodas(): Flow<List<Pelicula>>
    suspend fun obtenerPorId(id: Int): Pelicula?
    suspend fun agregar(nombre: String, descripcion: String, imagenUrl: String)
    suspend fun actualizar(id: Int, nombre: String, descripcion: String, imagenUrl: String)
    suspend fun eliminar(id: Int)

    // Fuentes simuladas en Flow para programación reactiva (Lab 4)
    fun obtenerFlujoPrecios(): Flow<Map<Int, Double>>
    fun obtenerFlujoDisponibilidad(): Flow<Map<Int, Boolean>>

    // Eventos one-time con Channel (Lab 6)
    fun obtenerEventosConfirmacion(): Flow<String>

    // DataStore Preferences (Lab 7)
    fun obtenerModoOscuro(): Flow<Boolean>
    suspend fun guardarModoOscuro(activo: Boolean)
}
