package com.cuevas.favoritemoviesapp.domain.util

/**
 * Estructura genérica reutilizable para gestionar colecciones de datos con estilo funcional (Kotlin puro).
 * Cumple con los requisitos de Clean Architecture para la capa Domain (sin dependencias de Android/Compose):
 * - Varianza `in` y `out`
 * - Type bounds con `where` y `Comparable`
 * - Función `inline` con `reified`
 * - Operadores funcionales (`map`, `filter`, `fold`, `reduce`)
 * - Scope functions (`apply`, `also`, `let`, `with`, `run`) con justificación semántica.
 */
class ContenedorGenerico<T>(
    elementosIniciales: List<T> = emptyList()
) {
    private val _elementos = mutableListOf<T>()

    val elementos: List<T>
        get() = _elementos.toList()

    init {
        /*
         * SCOPE FUNCTION ELEGIDA: 'apply'
         * JUSTIFICACIÓN: Se utiliza 'apply' sobre la lista mutable '_elementos' durante la inicialización
         * porque permite configurar y poblar la lista recién creada en el contexto del propio objeto ('this'),
         * retornando la lista configurada sin necesidad de variables intermedias.
         */
        _elementos.apply {
            addAll(elementosIniciales)
        }
    }

    // =========================================================================
    // 1. VARIANZA (out / in)
    // =========================================================================

    /**
     * Agrega elementos desde un Array cuyo tipo sea T o cualquier subtipo de T.
     * Varianza 'out': Produce elementos de tipo T (Productor). Se aplica 'out' sobre Array (invariante por defecto).
     */
    fun agregarDesdeFuente(fuente: Array<out T>) {
        /*
         * SCOPE FUNCTION ELEGIDA: 'also'
         * JUSTIFICACIÓN: Se elige 'also' para realizar una acción secundaria de registro (logging/notificación)
         * sobre el resultado de la operación sin alterar el valor de retorno ni modificar el flujo principal.
         */
        _elementos.addAll(fuente).also {
            println("Se han agregado ${fuente.size} elementos desde la fuente.")
        }
    }

    /**
     * Exporta los elementos del contenedor hacia una lista destino que acepta T o un supertipo de T.
     * Varianza 'in': Consume elementos de tipo T (Consumidor).
     */
    fun exportarADestino(destino: MutableList<in T>?) {
        /*
         * SCOPE FUNCTION ELEGIDA: 'let'
         * JUSTIFICACIÓN: Se elige 'let' junto con un safe-call (?.) para verificar de forma segura que el objeto
         * 'destino' no sea nulo antes de ejecutar la adición de elementos en el bloque contextual.
         */
        destino?.let { listaDestino ->
            listaDestino.addAll(_elementos)
        }
    }

    // =========================================================================
    // 2. TYPE BOUNDS (where C : Comparable<C>)
    // =========================================================================

    /**
     * Filtra elementos cuyo valor extraído sea estrictamente mayor a un límite determinado.
     * Restricción 'where': El tipo comparado R debe implementar Comparable<R>.
     */
    fun <R> obtenerElementosMayoresA(limite: R, selector: (T) -> R): List<T> where R : Comparable<R> {
        return _elementos.filter { elemento ->
            selector(elemento) > limite
        }
    }

    /**
     * Obtiene el elemento máximo dentro de una lista de elementos que implementen Comparable.
     * Restricción 'where': E debe ser subtipo de Comparable<E>.
     */
    fun <E> obtenerMayorNatural(elementosParaComparar: List<E>): E? where E : Comparable<E> {
        return elementosParaComparar.maxOrNull()
    }

    // =========================================================================
    // 3. FUNCIÓN INLINE CON PARÁMETRO REIFIED
    // =========================================================================

    /**
     * Filtra los elementos internos del contenedor devolviendo únicamente aquellos de un tipo específico R.
     * 'inline' + 'reified': Permite inspeccionar el tipo R en tiempo de ejecución (que normalmente se eliminaría por Type Erasure).
     */
    inline fun <reified R> filtrarPorTipo(): List<R> {
        return elementos.filterIsInstance<R>()
    }

    // =========================================================================
    // 4. OPERADORES FUNCIONALES (map, filter, fold, reduce)
    // =========================================================================

    /**
     * Transforma cada elemento de la colección a otro tipo R utilizando 'map'.
     */
    fun <R> transformar(transformacion: (T) -> R): List<R> {
        return _elementos.map(transformacion)
    }

    /**
     * Filtra la colección según una condición dada utilizando 'filter'.
     */
    fun filtrar(predicado: (T) -> Boolean): List<T> {
        return _elementos.filter(predicado)
    }

    /**
     * Combina todos los elementos partiendo de un valor inicial utilizando 'fold'.
     */
    fun <R> combinar(valorInicial: R, acumulador: (R, T) -> R): R {
        return _elementos.fold(valorInicial, acumulador)
    }

    /**
     * Reduce la colección acumulando sus elementos del mismo tipo utilizando 'reduce'.
     * Retorna null si la colección está vacía.
     */
    fun reducir(operacion: (T, T) -> T): T? {
        if (_elementos.isEmpty()) return null
        return _elementos.reduce(operacion)
    }

    // =========================================================================
    // OPERACIONES ADICIONALES Y SCOPE FUNCTIONS EXTRA (with, run)
    // =========================================================================

    /**
     * Agrega un único elemento si no es nulo.
     */
    fun agregar(item: T?) {
        /*
         * SCOPE FUNCTION ELEGIDA: 'let'
         * JUSTIFICACIÓN: Se utiliza 'let' para realizar una verificación de no nulidad segura (safe call ?.let)
         * asegurando que solo se agreguen objetos válidos a la lista.
         */
        item?.let { elementoValido ->
            _elementos.add(elementoValido)
        }
    }

    /**
     * Reemplaza o actualiza un elemento que cumpla con una condición.
     */
    fun actualizar(predicado: (T) -> Boolean, nuevoElemento: T): Boolean {
        val index = _elementos.indexOfFirst(predicado)
        return if (index != -1) {
            _elementos[index] = nuevoElemento
            true
        } else {
            false
        }
    }

    /**
     * Elimina elementos que cumplan una condición.
     */
    fun eliminar(predicado: (T) -> Boolean): Boolean {
        return _elementos.removeAll(predicado)
    }

    /**
     * Ejecuta múltiples operaciones sobre este contenedor utilizando 'with'.
     */
    fun <R> ejecutarCon(bloque: ContenedorGenerico<T>.() -> R): R {
        /*
         * SCOPE FUNCTION ELEGIDA: 'with'
         * JUSTIFICACIÓN: Se elige 'with' para agrupar llamadas a métodos de la instancia actual ('this')
         * de manera semántica y limpia, evitando repetir la referencia del objeto.
         */
        return with(this) {
            bloque()
        }
    }

    /**
     * Obtiene un resumen estructurado sobre el contenedor utilizando 'run'.
     */
    fun obtenerResumen(): String {
        /*
         * SCOPE FUNCTION ELEGIDA: 'run'
         * JUSTIFICACIÓN: Se elige 'run' para ejecutar un bloque de computación en el contexto de 'this'
         * y retornar el resultado transformado (un String descriptivo).
         */
        return run {
            "ContenedorGenerico posee ${_elementos.size} elementos almacenados."
        }
    }
}
