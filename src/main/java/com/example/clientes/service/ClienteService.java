package com.example.clientes.service;

import com.example.clientes.dto.ClienteRequest;
import com.example.clientes.dto.ClienteResponse;
import com.example.clientes.model.Cliente;
import com.example.clientes.model.ClienteVersion;
import com.example.clientes.repository.ClienteRepository;
import com.example.clientes.repository.ClienteVersionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteVersionRepository versionRepository;

    public ClienteService(ClienteRepository clienteRepository, ClienteVersionRepository versionRepository) {
        this.clienteRepository = clienteRepository;
        this.versionRepository = versionRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        // Aquí puedes adaptar según cómo obtengas la versión activa de cada cliente
        // Por ejemplo, buscando las versiones donde valido_hasta es nulo
        return versionRepository.findByValidoHastaIsNull().stream()
                .map(v -> {
                    Cliente c = clienteRepository.findById(v.getClienteId()).orElseThrow();
                    return ClienteResponse.of(c, v);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        Cliente cliente = buscar(id);
        ClienteVersion versionActual = versionRepository.findByClienteIdAndValidoHastaIsNull(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Versión activa no encontrada"));
        return ClienteResponse.of(cliente, versionActual);
    }

    public ClienteResponse crear(ClienteRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        // 1. Validar duplicados de email (si ya existe una versión activa con ese email)
        if (versionRepository.existsByEmailIgnoreCaseAndValidoHastaIsNull(emailNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese email");
        }

        // 2. Crear y guardar la entidad base Cliente
        Cliente cliente = new Cliente();
        cliente.setDireccion(limpiar(request.direccion()));
        cliente.setEmail(emailNormalizado);
        cliente.setNombre(request.nombre().trim());
        cliente.setTelefono(limpiar(request.telefono()));
        cliente.setTaxId(request.taxId().trim());
        cliente.setActivo(true);
        cliente.setCreadoEn(LocalDateTime.now());
        cliente.setActualizadoEn(LocalDateTime.now());

        Cliente clienteGuardado = clienteRepository.save(cliente);

        // 3. Crear y guardar la primera versión del cliente (numero = 1)
        LocalDateTime ahora = LocalDateTime.now();
        ClienteVersion primeraVersion = new ClienteVersion(
                clienteGuardado.getId(),
                1, // Número de versión inicial
                request,
                ahora
        );
        // Asegúrate de normalizar los campos dentro de la versión si lo deseas

        ClienteVersion versionGuardada = versionRepository.save(primeraVersion);

        // 4. Retornar usando el método .of() que espera ambos objetos
        return ClienteResponse.of(clienteGuardado, versionGuardada);
    }

    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        String emailNormalizado = request.email().trim().toLowerCase();

        // Validar si otro cliente ya tiene ese email
        versionRepository.findByEmailIgnoreCaseAndValidoHastaIsNull(emailNormalizado)
                .filter(v -> !v.getClienteId().equals(id))
                .ifPresent(v -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro cliente con ese email");
                });

        // Obtener la versión activa actual para cerrarla
        ClienteVersion versionActual = versionRepository.findByClienteIdAndValidoHastaIsNull(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Versión activa no encontrada"));

        // Si los datos son idénticos, no hace falta crear nueva versión
        if (versionActual.mismosDatos(request)) {
            return ClienteResponse.of(cliente, versionActual);
        }

        LocalDateTime ahora = LocalDateTime.now();

        // Cerrar la versión anterior
        versionActual.cerrar(ahora);
        versionRepository.save(versionActual);

        // Crear la nueva versión incrementando el número
        int nuevoNumero = versionActual.getNumero() + 1;
        ClienteVersion nuevaVersion = new ClienteVersion(
                id,
                nuevoNumero,
                request,
                ahora
        );
        ClienteVersion nuevaVersionGuardada = versionRepository.save(nuevaVersion);

        // Actualizar datos generales en la tabla cliente si es necesario
        cliente.setEmail(emailNormalizado);
        cliente.setNombre(request.nombre().trim());
        cliente.setActualizadoEn(ahora);
        clienteRepository.save(cliente);

        return ClienteResponse.of(cliente, nuevaVersionGuardada);
    }

    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        // Opcional: baja lógica (activo = false) o cerrar versiones
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado: " + id));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}