package com.goldencenter.goldencentergymapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.goldencenter.goldencentergymapi.model.Membresia;

/**
 * Repositorio de Membresia.
 */
@Repository
public interface MembresiaRepository extends JpaRepository<Membresia, Integer> {

    // RF-02.5: membresías de un cliente (por su id)
    List<Membresia> findByClienteIdCliente(Integer idCliente);
}