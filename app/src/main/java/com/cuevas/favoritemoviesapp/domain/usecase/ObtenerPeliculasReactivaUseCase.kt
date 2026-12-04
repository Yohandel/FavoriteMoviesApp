package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.domain.model.PeliculaConEstado
import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.flow.transform

/**
 * Caso de Uso que implementa un pipeline reactivo con Flow (Lab 4 & Lab 6 con Room).
 * Combina la lista reactiva de películas de Room con dos fuentes simuladas (precios + disponibilidad),
 * aplica operadores de transformación/filtrado y gestiona errores con retry/catch.
 */
class ObtenerPeliculasReactivaUseCase(
    private val repository: PeliculaRepository
) {
    operator fun invoke(): Flow<List<PeliculaConEstado>> {
        val flujoPeliculas = repository.obtenerTodas()
        val flujoPrecios = repository.obtenerFlujoPrecios()
        val flujoDisponibilidad = repository.obtenerFlujoDisponibilidad()

        // 1. COMBINAR FUENTES CON 'combine'
        return combine(flujoPeliculas, flujoPrecios, flujoDisponibilidad) { peliculasBase, mapaPrecios, mapaDisponibilidad ->
            peliculasBase.map { pelicula ->
                val precio = mapaPrecios[pelicula.id] ?: 3.99
                val disponible = mapaDisponibilidad[pelicula.id] ?: true
                PeliculaConEstado(
                    pelicula = pelicula,
                    precioAlquiler = precio,
                    disponible = disponible,
                    estadoTexto = if (disponible) "Disponible ($$precio USD)" else "No disponible"
                )
            }
        }
            // 2. OPERADOR DE TRANSFORMACIÓN 'transform'
            .transform { lista ->
                emit(lista)
            }
            // 3. OPERADOR 'map' Y 'filter'
            .map { listaPeliculas ->
                listaPeliculas.filter { it.precioAlquiler >= 0.0 }
            }
            // 4. MANEJO DE ERRORES CON 'retry' Y 'catch'
            .retry(retries = 2) { cause ->
                println("Error en pipeline reactivo, reintentando: ${cause.message}")
                true
            }
            .catch { exception ->
                println("Error capturado en el pipeline reactivo: ${exception.message}")
                emit(emptyList())
            }
    }
}
