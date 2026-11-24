package com.example.clientes.dto;

import com.example.clientes.model.ClienteVersion;

import java.time.LocalDateTime;

public record ClienteVersionResponse(Long clienteId, Long versionId, int numero,
                                     String nombre, String taxId, String email, String telefono, String direccion,
                                     LocalDateTime validoDesde, LocalDateTime validoHasta) {
    public static ClienteVersionResponse of(ClienteVersion v) {
        return new ClienteVersionResponse(v.getClienteId(), v.getId(), v.getNumero(), v.getNombre(),
                v.getTaxId(), v.getEmail(), v.getTelefono(), v.getDireccion(), v.getValidoDesde(), v.getValidoHasta());
    }
}