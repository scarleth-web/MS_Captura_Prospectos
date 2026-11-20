package com.example.captura_propectos_backend.controller

import com.example.captura_propectos_backend.model.Prospecto
import com.example.captura_propectos_backend.service.ProspectoService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/prospectos")
class ProspectoController(
    private val prospectoService: ProspectoService
) {

    @GetMapping
    fun listar(): ResponseEntity<List<Prospecto>> =
        ResponseEntity.ok(prospectoService.listarTodos())

    @GetMapping("/{id}")
    fun obtenerPorId(@PathVariable id: Long): ResponseEntity<Any> {
        val prospecto = prospectoService.obtenerPorId(id)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Prospecto no encontrado")
        return ResponseEntity.ok(prospecto)
    }

    @PostMapping
    fun crear(@RequestBody prospecto: Prospecto): ResponseEntity<Any> =
        prospectoService.crear(prospecto).fold(
            onSuccess = { ResponseEntity.status(HttpStatus.CREATED).body(it) },
            onFailure = { ResponseEntity.badRequest().body(it.message ?: "Error al crear prospecto") }
        )

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody prospecto: Prospecto): ResponseEntity<Any> =
        prospectoService.actualizar(id, prospecto).fold(
            onSuccess = { ResponseEntity.ok(it) },
            onFailure = {
                if (it is NoSuchElementException) {
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(it.message)
                } else {
                    ResponseEntity.badRequest().body(it.message ?: "Error al actualizar prospecto")
                }
            }
        )

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Any> =
        if (prospectoService.eliminar(id)) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body("Prospecto no encontrado")
        }
}