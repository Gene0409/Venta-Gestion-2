
package com.example.ventagestion2.domain.model

data class Convenio(
    val id: String,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val porcentajeComision: Double = 5.0,
    val activo: Boolean = true
)

object CatalogoConvenios {

    val convenios = listOf(
        Convenio(
            id = "DENT-001",
            nombre = "Plan dental familiar",
            categoria = "Dental",
            descripcion = "Evaluación y prestaciones dentales",
            porcentajeComision = 5.0
        ),
        Convenio(
            id = "AUTO-001",
            nombre = "Servicio automotriz",
            categoria = "Automotriz",
            descripcion = "Mantención y servicios para vehículos",
            porcentajeComision = 5.0
        ),
        Convenio(
            id = "VET-001",
            nombre = "Atención veterinaria",
            categoria = "Veterinario",
            descripcion = "Consultas y servicios veterinarios",
            porcentajeComision = 5.0
        ),
        Convenio(
            id = "OTRO-001",
            nombre = "Servicios generales",
            categoria = "Otros",
            descripcion = "Convenio de servicios generales",
            porcentajeComision = 5.0
        )
    )

    fun obtenerActivos(): List<Convenio> {
        return convenios.filter { it.activo }
    }

    fun obtenerPorCategoria(categoria: String): List<Convenio> {
        return obtenerActivos().filter {
            it.categoria.equals(categoria, ignoreCase = true)
        }
    }

    fun buscar(texto: String): List<Convenio> {
        if (texto.isBlank()) return obtenerActivos()

        return obtenerActivos().filter {
            it.nombre.contains(texto, ignoreCase = true) ||
                    it.categoria.contains(texto, ignoreCase = true) ||
                    it.descripcion.contains(texto, ignoreCase = true)
        }
    }

    fun obtenerPorId(id: String): Convenio? {
        return convenios.find { it.id == id && it.activo }
    }
}
