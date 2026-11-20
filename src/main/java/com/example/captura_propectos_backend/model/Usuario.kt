package com.example.captura_propectos_backend.model

import jakarta.persistence.*

@Entity
@Table(name = "usuarios")
data class Usuario(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false)
    val correo: String,

    @Column(nullable = false)
    val password: String,

    @Column(nullable = false)
    val nombre: String,

    val apellido: String = "",
    val fechaNacimiento: String = "",
    val aprobado: Boolean = false
)