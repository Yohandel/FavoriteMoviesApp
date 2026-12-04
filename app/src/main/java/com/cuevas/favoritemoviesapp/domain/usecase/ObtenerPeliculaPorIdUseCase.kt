package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.domain.model.Pelicula
import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository

class ObtenerPeliculaPorIdUseCase(
    private val repository: PeliculaRepository
) {
    suspend operator fun invoke(id: Int): Pelicula? {
        return repository.obtenerPorId(id)
    }
}
