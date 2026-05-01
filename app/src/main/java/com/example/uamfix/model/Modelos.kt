package com.example.uamfix.model

// Los roles de los usuarios
enum class RolUsuario { ADMINISTRADOR, DOCENTE, COLABORADOR }

// Los estados por los que va a pasar un reporte (¡Esto es lo que te estaba dando error!)
enum class EstadoReporte { PENDIENTE, EN_PROCESO, SOLUCIONADO }

data class Usuario(
    val identificador: String,
    val nombreCompleto: String,
    val rol: RolUsuario
)

// La plantilla del reporte ya con los campos nuevos de edificio y aula
data class Reporte(
    val identificadorReporte: String,
    val descripcionProblema: String,
    val edificio: String,
    val aula: String,
    val fechaHora: String,
    val nombreDocente: String,
    var nombreColaboradorAsignado: String? = null,
    var estadoActual: EstadoReporte = EstadoReporte.PENDIENTE // Por defecto nace como PENDIENTE
)