package com.example.captura_propectos_backend.service

import com.example.captura_propectos_backend.model.Prospecto
import com.example.captura_propectos_backend.repository.ProspectoRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service

@Service
class ProspectoService(
    private val prospectoRepository: ProspectoRepository
) {

    fun listarTodos(): List<Prospecto> = prospectoRepository.findAll()

    fun obtenerPorId(id: Long): Prospecto? = prospectoRepository.findById(id).orElse(null)

    fun crear(prospecto: Prospecto): Result<Prospecto> {
        val rutLimpio = prospecto.rut.trim().uppercase()
        val nombreLimpio = prospecto.nombre.trim()
        val correoLimpio = prospecto.correo.trim().lowercase()

        if (rutLimpio.isBlank() || nombreLimpio.isBlank() || correoLimpio.isBlank()) {
            return Result.failure(IllegalArgumentException("RUT, nombre y correo son obligatorios"))
        }
        if (prospectoRepository.findByRut(rutLimpio) != null) {
            return Result.failure(IllegalStateException("Ya existe un prospecto con el RUT $rutLimpio"))
        }

        return try {
            val nuevo = prospectoRepository.save(
                prospecto.copy(
                    id = null,
                    rut = rutLimpio,
                    nombre = nombreLimpio,
                    correo = correoLimpio,
                    telefono = prospecto.telefono.trim(),
                    emailCaptador = prospecto.emailCaptador.trim(),
                    estado = "SINCRONIZADO"
                )
            )
            Result.success(nuevo)
        } catch (_: DataIntegrityViolationException) {
            Result.failure(IllegalStateException("Ya existe un prospecto con el RUT $rutLimpio"))
        }
    }

    fun actualizar(id: Long, datos: Prospecto): Result<Prospecto> {
        val existente = prospectoRepository.findById(id).orElse(null)
            ?: return Result.failure(NoSuchElementException("Prospecto con id $id no encontrado"))

        val rutLimpio = if (datos.rut.isNotBlank()) datos.rut.trim().uppercase() else existente.rut
        val estadoLimpio = datos.estado.trim().ifBlank { existente.estado }.ifBlank { "SINCRONIZADO" }

        val actualizado = existente.copy(
            rut = rutLimpio,
            nombre = datos.nombre.trim().ifBlank { existente.nombre },
            correo = datos.correo.trim().lowercase().ifBlank { existente.correo },
            telefono = datos.telefono.trim().ifBlank { existente.telefono },
            nivelEducativo = datos.nivelEducativo.ifBlank { existente.nivelEducativo },
            curso = datos.curso.trim().ifBlank { existente.curso },
            modalidad = datos.modalidad.trim().ifBlank { existente.modalidad },
            canalContacto = datos.canalContacto.trim().ifBlank { existente.canalContacto },
            fechaCaptura = datos.fechaCaptura.trim().ifBlank { existente.fechaCaptura },
            estado = estadoLimpio,
            emailCaptador = datos.emailCaptador.trim().ifBlank { existente.emailCaptador }
        )
        return Result.success(prospectoRepository.save(actualizado))
    }

    fun eliminar(id: Long): Boolean {
        if (!prospectoRepository.existsById(id)) return false
        prospectoRepository.deleteById(id)
        return true
    }
}