package com.portfolio.pricingcrm.service;

import com.portfolio.pricingcrm.dto.ClienteRequest;
import com.portfolio.pricingcrm.dto.ClienteResponse;
import com.portfolio.pricingcrm.exception.RecursoNoEncontradoException;
import com.portfolio.pricingcrm.model.Cliente;
import com.portfolio.pricingcrm.repository.ClienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll(Sort.by("id")).stream().map(ClienteResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.desde(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        String email = normalizar(request.email());
        if (clienteRepository.existsByEmail(email)) {
            throw new IllegalStateException("Ya existe un cliente con el email '" + email + "'");
        }
        Cliente cliente = new Cliente(request.nombre().trim(), email, request.tipo());
        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        String email = normalizar(request.email());

        boolean emailEnUsoPorOtro = clienteRepository.findByEmail(email)
                .filter(otro -> !otro.getId().equals(id))
                .isPresent();
        if (emailEnUsoPorOtro) {
            throw new IllegalStateException("Ya existe un cliente con el email '" + email + "'");
        }

        cliente.setNombre(request.nombre().trim());
        cliente.setEmail(email);
        cliente.setTipo(request.tipo());
        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    /**
     * Borra el cliente. Si ya tiene cotizaciones, la base lo impide y la API responde 409.
     */
    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        clienteRepository.delete(cliente);
        clienteRepository.flush(); // fuerza el borrado ahora para que un error de integridad salga acá
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", id));
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
