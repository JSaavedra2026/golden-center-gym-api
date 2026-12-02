package com.goldencenter.goldencentergymapi.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.goldencenter.goldencentergymapi.model.Cliente;
import com.goldencenter.goldencentergymapi.model.Membresia;
import com.goldencenter.goldencentergymapi.repository.ClienteRepository;
import com.goldencenter.goldencentergymapi.repository.MembresiaRepository;

/**
 * Servicio de Membresia.
 * Calcula la fecha de vencimiento y valida la vigencia de cada membresía.
 */
@Service
public class MembresiaService {

    private final MembresiaRepository membresiaRepository;
    private final ClienteRepository clienteRepository;

    public MembresiaService(MembresiaRepository membresiaRepository,
                            ClienteRepository clienteRepository) {
        this.membresiaRepository = membresiaRepository;
        this.clienteRepository = clienteRepository;
    }

    // Consultar todas las membresías
    @Transactional
    public List<Membresia> listar() {
        List<Membresia> lista = membresiaRepository.findAll();
        lista.forEach(this::actualizarVigencia);
        return lista;
    }

    // Consultar una membresía por id
    @Transactional
    public Membresia buscarPorId(Integer id) {
        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe una membresía con id " + id));
        actualizarVigencia(membresia);
        return membresia;
    }

    // RF-02.5: consultar las membresías (y su estado) de un cliente
    @Transactional
    public List<Membresia> buscarPorCliente(Integer idCliente) {
        if (!clienteRepository.existsById(idCliente)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe un cliente con id " + idCliente);
        }
        List<Membresia> lista = membresiaRepository.findByClienteIdCliente(idCliente);
        lista.forEach(this::actualizarVigencia);
        return lista;
    }

    // RF-01.5, RF-02.2 y RF-02.3: asignar membresía a un cliente
    @Transactional
    public Membresia crear(Membresia membresia) {
        Integer idCliente = membresia.getCliente().getIdCliente();
        if (idCliente == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debe indicar el idCliente dentro de 'cliente'");
        }

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un cliente con id " + idCliente));

        if ("Inactivo".equals(cliente.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede asignar una membresía a un cliente inactivo");
        }

        membresia.setIdMembresia(null);
        membresia.setCliente(cliente);
        membresia.setFechaVencimiento(
                membresia.getFechaInicio().plusDays(membresia.getDuracion()));
        membresia.setEstado("Activa");
        actualizarVigencia(membresia);
        return membresiaRepository.save(membresia);
    }

    // Actualizar datos de una membresía (el cliente no cambia)
    @Transactional
    public Membresia actualizar(Integer id, Membresia datos) {
        Membresia existente = buscarPorId(id);

        existente.setTipoMembresia(datos.getTipoMembresia());
        existente.setDuracion(datos.getDuracion());
        existente.setCosto(datos.getCosto());
        existente.setFechaInicio(datos.getFechaInicio());
        existente.setFechaVencimiento(
                datos.getFechaInicio().plusDays(datos.getDuracion()));
        actualizarVigencia(existente);
        return membresiaRepository.save(existente);
    }

    // Desactivar sin borrar (protege los pagos asociados)
    @Transactional
    public Membresia desactivar(Integer id) {
        Membresia membresia = buscarPorId(id);
        membresia.setEstado("Inactiva");
        return membresiaRepository.save(membresia);
    }

    // RF-02.4: define si la membresía está ACTIVA o VENCIDA según la fecha de hoy
    private void actualizarVigencia(Membresia membresia) {
        if ("Inactiva".equals(membresia.getEstado())) {
            return;
        }
        if (membresia.getFechaVencimiento().isBefore(LocalDate.now())) {
            membresia.setEstado("Vencida");
        } else {
            membresia.setEstado("Activa");
        }
    }
}
