package com.example.captura_propectos_backend.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "prospectos")
data class Prospecto(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    val rut: String,

    @Column(nullable = false)
    val nombre: String,

    @Column(nullable = false)
    val correo: String,

    @Column(nullable = false)
    val telefono: String,

    @Column(nullable = false)
    val nivelEducativo: String,

    @Column(nullable = false)
    val curso: String,

    @Column(nullable = false)
    val modalidad: String,

    @Column(nullable = false)
    val canalContacto: String,

    @Column(nullable = false)
    val fechaCaptura: String,

    @Column(nullable = false)
    val estado: String = "SINCRONIZADO",

    @Column(nullable = false)
    val emailCaptador: String = ""
)