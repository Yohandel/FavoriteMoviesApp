package com.cuevas.favoritemoviesapp.domain.util

import com.cuevas.favoritemoviesapp.domain.model.Pelicula
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContenedorGenericoTest {

    @Test
    fun testContenedorVarianzaYOperaciones() {
        val contenedor = ContenedorGenerico<Pelicula>()

        // Test Varianza out
        val peliculasArray: Array<Pelicula> = arrayOf(
            Pelicula(1, "A Movie", "Desc A", "http://url1"),
            Pelicula(2, "B Movie", "Desc B", "http://url2")
        )
        contenedor.agregarDesdeFuente(peliculasArray)
        assertEquals(2, contenedor.elementos.size)

        // Test Varianza in
        val destinoList = mutableListOf<Any>()
        contenedor.exportarADestino(destinoList)
        assertEquals(2, destinoList.size)

        // Test Type Bound (where R : Comparable<R>)
        val mayoresA1 = contenedor.obtenerElementosMayoresA(1) { it.id }
        assertEquals(1, mayoresA1.size)
        assertEquals(2, mayoresA1.first().id)

        val peliculas = contenedor.elementos
        val mayorPelicula = contenedor.obtenerMayorNatural(peliculas)
        assertNotNull(mayorPelicula)

        // Test reified inline function
        val soloPeliculas = contenedor.filtrarPorTipo<Pelicula>()
        assertEquals(2, soloPeliculas.size)

        // Test Operadores Funcionales (map, filter, fold, reduce)
        val nombres = contenedor.transformar { it.nombre }
        assertEquals(listOf("A Movie", "B Movie"), nombres)

        val filtradas = contenedor.filtrar { it.id == 1 }
        assertEquals(1, filtradas.size)

        val totalCaracteres = contenedor.combinar(0) { acc, pelicula -> acc + pelicula.nombre.length }
        assertTrue(totalCaracteres > 0)

        val resumenPeliculas = contenedor.reducir { acc, pelicula ->
            acc.copy(nombre = "${acc.nombre} & ${pelicula.nombre}")
        }
        assertEquals("A Movie & B Movie", resumenPeliculas?.nombre)

        // Test Scope Functions (with, run)
        val resumen = contenedor.obtenerResumen()
        assertTrue(resumen.contains("2"))

        val resultadoCon = contenedor.ejecutarCon {
            elementos.size
        }
        assertEquals(2, resultadoCon)
    }
}
