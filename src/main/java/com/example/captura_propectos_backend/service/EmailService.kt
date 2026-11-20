package com.example.captura_propectos_backend.service

import jakarta.mail.internet.MimeMessage
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Service

@Service
class EmailService(
    private val mailSender: JavaMailSender,
    @Value("\${app.base-url:http://localhost:8080}")
    private val baseUrl: String
) {

    fun enviarCorreoValidacion(destinatario: String, nombre: String, usuarioId: Long) {
        val mimeMessage: MimeMessage = mailSender.createMimeMessage()
        val helper = MimeMessageHelper(mimeMessage, "utf-8")

        val cleanBaseUrl = baseUrl.trimEnd('/')
        val enlaceAprobacion = "$cleanBaseUrl/api/usuarios/aprobar/$usuarioId"

        val htmlMsg = """
            <div style="font-family: Arial, sans-serif; padding: 20px; color: #333;">
                <h2 style="color: #2c3e50;">Validación de Registro - CapturaProspectos</h2>
                <p>Hola <b>$nombre</b>,</p>
                <p>Tu registro se ha completado con éxito. Para activar tu cuenta institucional de Duoc UC, haz clic en el siguiente botón:</p>
                <br>
                <a href="$enlaceAprobacion" style="background-color: #27ae60; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold; display: inline-block;">Aceptar Registro</a>
                <br><br>
                <p style="font-size: 12px; color: #7f8c8d;">Si no solicitaste este registro, puedes ignorar este mensaje.</p>
            </div>
        """.trimIndent()

        helper.setTo(destinatario)
        helper.setSubject("Valida tu cuenta - CapturaProspectos")
        helper.setText(htmlMsg, true)

        mailSender.send(mimeMessage)
    }
}