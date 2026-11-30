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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.goldencenter.goldencentergymapi.model.Cliente;
import com.goldencenter.goldencentergymapi.service.ClienteService;

import jakarta.validation.Valid;

/**
 * Controlador REST del módulo de clientes.
 * URL base: http://localhost:8080/clientes
 */
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // GET /clientes -> lista todos los clientes
    @GetMapping
    public List<Cliente> listar() {
        return clienteService.listar();
    }

    // GET /clientes/1 -> consulta un cliente por id
    @GetMapping("/{id}")
    public Cliente buscarPorId(@PathVariable Integer id) {
        return clienteService.buscarPorId(id);
    }

    // GET /clientes/documento/1234567890 -> consulta por documento
    @GetMapping("/documento/{documento}")
    public Cliente buscarPorDocumento(@PathVariable String documento) {
        return clienteService.buscarPorDocumento(documento);
    }

    // GET /clientes/buscar?nombre=ana -> busca por nombre
    @GetMapping("/buscar")
    public List<Cliente> buscarPorNombre(@RequestParam String nombre) {
        return clienteService.buscarPorNombre(nombre);
    }

    // POST /clientes -> registra un cliente nuevo
    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody Cliente cliente) {
        Cliente creado = clienteService.crear(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // PUT /clientes/1 -> actualiza un cliente existente
    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Integer id,
                              @Valid @RequestBody Cliente cliente) {
        return clienteService.actualizar(id, cliente);
    }

    // DELETE /clientes/1 -> desactiva el cliente (no borra su historial)
    @DeleteMapping("/{id}")
    public Cliente desactivar(@PathVariable Integer id) {
        return clienteService.desactivar(id);
    }
}