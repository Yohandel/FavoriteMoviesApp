package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository

class EliminarPeliculaUseCase(
    private val repository: PeliculaRepository
) {
    suspend operator fun invoke(id: Int) {
        repository.eliminar(id)
    }
}
