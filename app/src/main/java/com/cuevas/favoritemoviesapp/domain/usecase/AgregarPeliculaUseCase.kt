package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository

class AgregarPeliculaUseCase(
    private val repository: PeliculaRepository
) {
    suspend operator fun invoke(nombre: String, descripcion: String, imagenUrl: String) {
        repository.agregar(nombre, descripcion, imagenUrl)
    }
}
