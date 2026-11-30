package com.goldencenter.goldencentergymapi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.goldencenter.goldencentergymapi.model.Membresia;
import com.goldencenter.goldencentergymapi.service.MembresiaService;

import jakarta.validation.Valid;

/**
 * Controlador REST del módulo de membresías.
 * URL base: http://localhost:8080/membresias
 */
@RestController
@RequestMapping("/membresias")
public class MembresiaController {

    private final MembresiaService membresiaService;

    public MembresiaController(MembresiaService membresiaService) {
        this.membresiaService = membresiaService;
    }

    // GET /membresias -> lista todas
    @GetMapping
    public List<Membresia> listar() {
        return membresiaService.listar();
    }

    // GET /membresias/1 -> consulta por id
    @GetMapping("/{id}")
    public Membresia buscarPorId(@PathVariable Integer id) {
        return membresiaService.buscarPorId(id);
    }

    // GET /membresias/cliente/1 -> membresías de un cliente
    @GetMapping("/cliente/{idCliente}")
    public List<Membresia> buscarPorCliente(@PathVariable Integer idCliente) {
        return membresiaService.buscarPorCliente(idCliente);
    }

    // POST /membresias -> asigna una membresía a un cliente
    @PostMapping
    public ResponseEntity<Membresia> crear(@Valid @RequestBody Membresia membresia) {
        Membresia creada = membresiaService.crear(membresia);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // PUT /membresias/1 -> actualiza una membresía
    @PutMapping("/{id}")
    public Membresia actualizar(@PathVariable Integer id,
                                @Valid @RequestBody Membresia membresia) {
        return membresiaService.actualizar(id, membresia);
    }

    // DELETE /membresias/1 -> desactiva la membresía
    @DeleteMapping("/{id}")
    public Membresia desactivar(@PathVariable Integer id) {
        return membresiaService.desactivar(id);
    }
}