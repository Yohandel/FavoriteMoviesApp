package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.data.repository.PeliculaRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObtenerPeliculasReactivaUseCaseTest {

    @Test
    fun testPipelineReactivoFlow() = runBlocking {
        val useCase = ObtenerPeliculasReactivaUseCase(PeliculaRepositoryImpl)
        val resultado = useCase().first()

        assertNotNull(resultado)
        assertTrue(resultado.isNotEmpty())

        val primerElemento = resultado.first()
        assertNotNull(primerElemento.pelicula)
        assertTrue(primerElemento.precioAlquiler > 0)
        assertTrue(primerElemento.estadoTexto.isNotBlank())
    }
}
