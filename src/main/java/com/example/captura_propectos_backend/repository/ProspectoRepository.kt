package com.example.captura_propectos_backend.repository

import com.example.captura_propectos_backend.model.Prospecto
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProspectoRepository : JpaRepository<Prospecto, Long> {
    fun findByRut(rut: String): Prospecto?


}