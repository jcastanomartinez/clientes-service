package com.example.clientes.dto;

import com.example.clientes.model.Cliente;
import java.time.LocalDateTime;

public record ClienteResponse(
    Long id,
    String nombre,
    String apellidos,
    String email,
    String telefono,
    String direccion,

    String taxId,

    LocalDateTime creadoEn,
    LocalDateTime actualizadoEn
) {
    public static ClienteResponse from(Cliente cliente) {
        return new ClienteResponse(
            cliente.getId(),
            cliente.getNombre(),
            cliente.getApellidos(),
            cliente.getEmail(),
            cliente.getTelefono(),
            cliente.getDireccion(),
            cliente.getTaxId(),
            cliente.getCreadoEn(),
            cliente.getActualizadoEn()
        );
    }
}
