package com.cuevas.favoritemoviesapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cuevas.favoritemoviesapp.data.local.entity.PeliculaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PeliculaDao {
    @Query("SELECT * FROM peliculas ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<PeliculaEntity>>

    @Query("SELECT * FROM peliculas WHERE id = :id")
    suspend fun obtenerPorId(id: Int): PeliculaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(pelicula: PeliculaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(peliculas: List<PeliculaEntity>)

    @Update
    suspend fun actualizar(pelicula: PeliculaEntity)

    @Query("DELETE FROM peliculas WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    @Query("SELECT COUNT(*) FROM peliculas")
    suspend fun contar(): Int
}
