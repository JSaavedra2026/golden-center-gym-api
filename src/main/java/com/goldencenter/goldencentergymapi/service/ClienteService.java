package com.goldencenter.goldencentergymapi.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.goldencenter.goldencentergymapi.model.Cliente;
import com.goldencenter.goldencentergymapi.repository.ClienteRepository;

/**
 * Servicio de Cliente.
 * Contiene la lógica de negocio del módulo de clientes.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    // Inyección de dependencias por constructor
    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // Consultar todos los clientes
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    // Consultar un cliente por su id
    public Cliente buscarPorId(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un cliente con id " + id));
    }

    // RF-01.2: buscar por número de documento
    public Cliente buscarPorDocumento(String documento) {
        return clienteRepository.findByDocumento(documento)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un cliente con documento " + documento));
    }

    // RF-01.2: buscar por nombre (coincidencia parcial)
    public List<Cliente> buscarPorNombre(String nombre) {
        return clienteRepository.findByNombreCompletoContainingIgnoreCase(nombre);
    }

    // RF-01.1 y RF-01.6: registrar cliente validando duplicados
    @Transactional
    public Cliente crear(Cliente cliente) {
        if (clienteRepository.existsByDocumento(cliente.getDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el documento " + cliente.getDocumento());
        }
        if (clienteRepository.existsByCorreo(cliente.getCorreo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el correo " + cliente.getCorreo());
        }
        cliente.setIdCliente(null);
        cliente.setEstado("Activo");
        return clienteRepository.save(cliente);
    }

    // RF-01.3: actualizar datos de un cliente existente
    @Transactional
    public Cliente actualizar(Integer id, Cliente datos) {
        Cliente existente = buscarPorId(id);

        // Solo se valida duplicado si el documento o el correo cambiaron
        if (!existente.getDocumento().equals(datos.getDocumento())
                && clienteRepository.existsByDocumento(datos.getDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el documento " + datos.getDocumento());
        }
        if (!existente.getCorreo().equalsIgnoreCase(datos.getCorreo())
                && clienteRepository.existsByCorreo(datos.getCorreo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el correo " + datos.getCorreo());
        }

        existente.setNombreCompleto(datos.getNombreCompleto());
        existente.setDocumento(datos.getDocumento());
        existente.setCorreo(datos.getCorreo());
        existente.setTelefono(datos.getTelefono());
        return clienteRepository.save(existente);
    }

    // RF-01.4: desactivar sin eliminar el historial
    @Transactional
    public Cliente desactivar(Integer id) {
        Cliente cliente = buscarPorId(id);
        cliente.setEstado("Inactivo");
        return clienteRepository.save(cliente);
    }
}
