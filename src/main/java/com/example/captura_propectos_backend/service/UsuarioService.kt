package com.example.captura_propectos_backend.service

import com.example.captura_propectos_backend.model.Usuario
import com.example.captura_propectos_backend.repository.UsuarioRepository
import org.springframework.stereotype.Service

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val emailService: EmailService
) {

    fun registrarUsuario(usuario: Usuario): String {
        val correoLimpio = usuario.correo.trim().lowercase()

        if (usuarioRepository.findByCorreo(correoLimpio) != null) {
            throw IllegalArgumentException("El correo ya se encuentra registrado.")
        }

        if (!correoLimpio.endsWith("@duocuc.cl") && !correoLimpio.endsWith("@profesor.duoc.cl")) {
            throw IllegalArgumentException("Debe utilizar un correo institucional de Duoc UC.")
        }

        val usuarioParaGuardar = usuario.copy(
            correo = correoLimpio,
            nombre = usuario.nombre.trim(),
            apellido = usuario.apellido.trim(),
            aprobado = false
        )

        val usuarioGuardado = usuarioRepository.save(usuarioParaGuardar)

        emailService.enviarCorreoValidacion(
            destinatario = usuarioGuardado.correo,
            nombre = usuarioGuardado.nombre,
            usuarioId = usuarioGuardado.id
        )

        return "Registro exitoso. Cuenta pendiente de validación institucional."
    }

    fun iniciarSesion(correo: String, password: String): Usuario {
        val correoLimpio = correo.trim().lowercase()
        val usuario = usuarioRepository.findByCorreo(correoLimpio)
            ?: throw IllegalArgumentException("La cuenta de usuario no se encuentra registrada en el sistema.")

        if (usuario.password != password) {
            throw IllegalArgumentException("Contraseña incorrecta.")
        }

        return usuario
    }

    fun aprobarUsuario(id: Long): Boolean {
        val usuarioOpt = usuarioRepository.findById(id)
        if (usuarioOpt.isPresent) {
            val usuario = usuarioOpt.get()
            val usuarioActualizado = usuario.copy(aprobado = true)
            usuarioRepository.save(usuarioActualizado)
            return true
        }
        return false
    }
}