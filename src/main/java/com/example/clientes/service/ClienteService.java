package com.example.clientes.service;

import com.example.clientes.dto.ClienteRequest;
import com.example.clientes.dto.ClienteResponse;
import com.example.clientes.model.Cliente;
import com.example.clientes.repository.ClienteRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll().stream().map(ClienteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.from(buscar(id));
    }

    public ClienteResponse crear(ClienteRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese email");
        }

        Cliente cliente = new Cliente(
            request.nombre().trim(),
            request.apellidos().trim(),
            request.email().trim().toLowerCase(),
            limpiar(request.telefono()),
            limpiar(request.direccion()),
            request.taxId().trim()
        );
        return ClienteResponse.from(repository.save(cliente));
    }

    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        repository.findByEmailIgnoreCase(request.email())
            .filter(otro -> !otro.getId().equals(id))
            .ifPresent(otro -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro cliente con ese email");
            });

        cliente.setNombre(request.nombre().trim());
        cliente.setApellidos(request.apellidos().trim());
        cliente.setEmail(request.email().trim().toLowerCase());
        cliente.setTelefono(limpiar(request.telefono()));
        cliente.setDireccion(limpiar(request.direccion()));

        return ClienteResponse.from(repository.save(cliente));
    }

    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        repository.delete(cliente);
    }

    private Cliente buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado: " + id));
    }


    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
