package com.cuevas.favoritemoviesapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cuevas.favoritemoviesapp.domain.model.Pelicula

@Entity(tableName = "peliculas")
data class PeliculaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val imagenUrl: String,
    @ColumnInfo(name = "esFavorita", defaultValue = "0")
    val esFavorita: Boolean = false
)

fun PeliculaEntity.toDomainModel(): Pelicula {
    return Pelicula(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        imagenUrl = imagenUrl,
        esFavorita = esFavorita
    )
}

fun Pelicula.toEntity(): PeliculaEntity {
    return PeliculaEntity(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        imagenUrl = imagenUrl,
        esFavorita = esFavorita
    )
}
