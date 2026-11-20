package com.example.captura_propectos_backend.controller

import com.example.captura_propectos_backend.model.Usuario
import com.example.captura_propectos_backend.service.UsuarioService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

data class LoginRequest(
    val correo: String,
    val password: String
)

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(
    private val usuarioService: UsuarioService
) {

    @PostMapping("/registro")
    fun registrarUsuario(@RequestBody usuario: Usuario): ResponseEntity<String> {
        return try {
            val mensaje = usuarioService.registrarUsuario(usuario)
            ResponseEntity.ok(mensaje)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(e.message ?: "Datos de registro inválidos")
        } catch (e: Exception) {
            ResponseEntity.internalServerError().body("Error interno en el servidor: ${e.message}")
        }
    }

    @PostMapping("/login")
    fun iniciarSesion(@RequestBody request: LoginRequest): ResponseEntity<Any> {
        return try {
            val usuario = usuarioService.iniciarSesion(request.correo, request.password)
            ResponseEntity.ok(usuario)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(e.message ?: "Credenciales inválidas")
        } catch (e: Exception) {
            ResponseEntity.internalServerError().body("Error interno en el servidor: ${e.message}")
        }
    }

    @GetMapping("/aprobar/{id}")
    fun aprobarRegistro(@PathVariable id: Long): ResponseEntity<String> {
        val exito = usuarioService.aprobarUsuario(id)
        return if (exito) {
            ResponseEntity.ok()
                .body("<h1 style='color: green; font-family: Arial;'>¡Cuenta aprobada con éxito! Ya puedes cerrar esta ventana y usar la aplicación.</h1>")
        } else {
            ResponseEntity.badRequest()
                .body("<h1 style='color: red; font-family: Arial;'>Error: No se encontró el usuario a aprobar.</h1>")
        }
    }
}