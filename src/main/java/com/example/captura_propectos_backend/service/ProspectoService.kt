package com.example.captura_propectos_backend.service

import com.example.captura_propectos_backend.model.Prospecto
import com.example.captura_propectos_backend.repository.ProspectoRepository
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

        val nuevo = prospectoRepository.save(
            prospecto.copy(
                id = null,
                rut = rutLimpio,
                nombre = nombreLimpio,
                correo = correoLimpio,
                estado = prospecto.estado.ifBlank { "SINCRONIZADO" }
            )
        )
        return Result.success(nuevo)
    }

    fun actualizar(id: Long, datos: Prospecto): Result<Prospecto> {
        val existente = prospectoRepository.findById(id).orElse(null)
            ?: return Result.failure(NoSuchElementException("Prospecto con id $id no encontrado"))

        val rutLimpio = if (datos.rut.isNotBlank()) datos.rut.trim().uppercase() else existente.rut

        val actualizado = existente.copy(
            rut = rutLimpio,
            nombre = datos.nombre.trim().ifBlank { existente.nombre },
            correo = datos.correo.trim().lowercase().ifBlank { existente.correo },
            telefono = datos.telefono.trim().ifBlank { existente.telefono },
            nivelEducativo = datos.nivelEducativo.ifBlank { existente.nivelEducativo },
            curso = datos.curso.ifBlank { existente.curso },
            modalidad = datos.modalidad.ifBlank { existente.modalidad },
            canalContacto = datos.canalContacto.ifBlank { existente.canalContacto },
            fechaCaptura = datos.fechaCaptura.ifBlank { existente.fechaCaptura },
            estado = datos.estado.ifBlank { existente.estado },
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