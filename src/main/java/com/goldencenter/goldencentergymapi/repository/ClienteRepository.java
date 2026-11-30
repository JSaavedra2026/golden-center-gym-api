package com.goldencenter.goldencentergymapi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.goldencenter.goldencentergymapi.model.Cliente;

/**
 * Repositorio de Cliente.
 * JpaRepository ya trae las operaciones CRUD (guardar, buscar, listar, eliminar).
 * Aquí se agregan solo las consultas propias del módulo.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    // RF-01.2: buscar un cliente por número de documento
    Optional<Cliente> findByDocumento(String documento);

    // RF-01.2: buscar clientes por nombre (parcial, sin importar mayúsculas)
    List<Cliente> findByNombreCompletoContainingIgnoreCase(String nombre);

    // RF-01.6: validar que no se duplique el documento
    boolean existsByDocumento(String documento);

    // Validar que no se duplique el correo
    boolean existsByCorreo(String correo);
}