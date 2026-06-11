package com.example.stuperfan

data class Estudiante (
    val nombre: String,
    val calificacion: Int?, // 0 - 100
    val asistencia: Int, // 0 - 100%
    val asesor: String?
)