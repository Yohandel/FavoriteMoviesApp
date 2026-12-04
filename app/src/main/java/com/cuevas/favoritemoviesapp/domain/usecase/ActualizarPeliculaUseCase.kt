package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository

class ActualizarPeliculaUseCase(
    private val repository: PeliculaRepository
) {
    suspend operator fun invoke(id: Int, nombre: String, descripcion: String, imagenUrl: String) {
        repository.actualizar(id, nombre, descripcion, imagenUrl)
    }
}
