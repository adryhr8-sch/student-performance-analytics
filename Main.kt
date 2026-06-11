package com.example.stuperfan

fun main() {
    val estudiantes = listOf(
        Estudiante("Ana Pérez", 95, 98, "Dra. López"),
        Estudiante("Bruno García", 82, 88, "Profa. Ruiz"),
        Estudiante("Camila Soto", 74, 92, "Mtro. Fernández"),
        Estudiante("David Ortega", 58, 70, null),
        Estudiante("Elena Martínez", null, 85, "Dra. López"),
        Estudiante("Fernando Rivas", 91, 65, "Profa. Ruiz"),
        Estudiante("Gabriela Luna", 66, 78, "Mtro. Fernández"),
        Estudiante("Hugo Torres", 49, 60, null),
        Estudiante("Isabel Cruz", 88, 93, "Dra. López"),
        Estudiante("Javier Melo", 77, 80, "Profa. Ruiz"),
        Estudiante("Karen Díaz", 55, 72, "Mtro. Fernández"),
        Estudiante("Luis Peña", 100, 99, "Dra. López"),
        Estudiante("María Salas", 69, 82, null),
        Estudiante("Noelia Vega", null, 55, "Profa. Ruiz"),
        Estudiante("Óscar León", 81, 94, "Mtro. Fernández")
    )

    println("=== Reporte completo de estudiantes ===")
    estudiantes.map { estudiante ->
        val categoria = clasificarDesempeno(estudiante)
        val riesgo = if (estaEnRiesgo(estudiante)) "SÍ" else "NO"
        val calificacionTexto = estudiante.calificacion?.toString() ?: "No registrada"
        val asesorTexto = estudiante.asesor ?: "No asignado"
        val faltantes = listOf(
            estudiante.calificacion ?: "Falta calificación",
            estudiante.asesor ?: "Falta asesor"
        )

        "Nombre: ${estudiante.nombre}\n" +
                "  Calificación: $calificacionTexto\n" +
                "  Asistencia: ${estudiante.asistencia}%\n" +
                "  Asesor: $asesorTexto\n" +
                "  Desempeño: $categoria\n" +
                "  En riesgo: $riesgo\n" +
                ("  Atención: ${faltantes.joinToString(", ")}\n")
    }.forEach(::println)


    println("=== Estudiantes en situación de riesgo ===")
    val listaRiesgo = estudiantes.filter(::estaEnRiesgo)

    if (listaRiesgo.isEmpty()) {
        println("No se identificaron estudiantes en riesgo en este grupo.")
        return
    }

    listaRiesgo.map { estudiante ->
        val categoria = clasificarDesempeno(estudiante)
        val asesorTexto = estudiante.asesor ?: "No asignado"
        "- ${estudiante.nombre}: Categoría=$categoria, Asistencia=${estudiante.asistencia}%, Asesor=$asesorTexto"
    }.forEach(::println)


    println("=== Agrupación por nivel de desempeño ===")
    val grupos = estudiantes.groupBy(::clasificarDesempeno)

    grupos.entries
        .sortedBy { it.key }
        .forEach { (categoria, grupo) ->
            println("$categoria (${grupo.size})")
            grupo.map { it.nombre }.forEach { nombre -> println("  - $nombre") }
        }


    println("=== Indicadores generales del grupo ===")
    val calificacionesValidas = estudiantes.mapNotNull { it.calificacion }
    val promedioGeneral = if (calificacionesValidas.isNotEmpty()) {
        calificacionesValidas.average()
    } else {
        0.0
    }
    val porcentajeRiesgo = estudiantes
        .count(::estaEnRiesgo)
        .let { riesgo -> riesgo * 100.0 / estudiantes.size }

    val conteoPorCategoria = estudiantes
        .groupingBy(::clasificarDesempeno)
        .eachCount()

    println("Promedio general del grupo: ${"%.2f".format(promedioGeneral)}")
    println("Porcentaje de estudiantes en riesgo: ${"%.2f".format(porcentajeRiesgo)}%")
    println("Cantidad de estudiantes por categoría:")
    conteoPorCategoria.entries
        .sortedBy { it.key }
        .forEach { (categoria, cantidad) -> println("  $categoria: $cantidad") }


    println("=== Resumen ejecutivo ===")
    val total = estudiantes.size
    val riesgo = estudiantes.count(::estaEnRiesgo)
    val completos = estudiantes.count { it.calificacion != null && it.asesor != null }
    val faltantes = total - completos
    val porcentajeCompletos = completos * 100.0 / total

    println("Total de estudiantes: $total")
    println("Registros completos: $completos (${"%.2f".format(porcentajeCompletos)}%)")
    println("Registros incompletos: $faltantes")
    println("Estudiantes en riesgo: $riesgo")
    println("Situación general: ${generarSituacionGeneral(estudiantes)}")
}

private fun clasificarDesempeno(estudiante: Estudiante): String {
    return when (estudiante.calificacion ?: "Sin calificación") {
        in 90..100 -> "Excelente"
        in 80..89 -> "Bueno"
        in 70..79 -> "Satisfactorio"
        in 60..69 -> "Advertencia"
        in 0..59 -> "Riesgo"
        else -> "Calificación inválida"
    }
}

private fun estaEnRiesgo(estudiante: Estudiante): Boolean {
    val calificacion = estudiante.calificacion
    val riesgoAcademico = calificacion?.let { it < 60 } ?: true
    val informacionIncompleta = calificacion == null || estudiante.asesor == null

    return riesgoAcademico || (estudiante.asistencia < 75) || informacionIncompleta
}

private fun generarSituacionGeneral(estudiantes: List<Estudiante>): String {
    val porcentajeRiesgo = estudiantes.count(::estaEnRiesgo) * 100.0 / estudiantes.size
    return when {
        porcentajeRiesgo >= 50.0 -> "Grupo en riesgo alto"
        porcentajeRiesgo >= 25.0 -> "Grupo con atención prioritaria"
        else -> "Grupo con desempeño aceptable"
    }
}
