package com.example.clientes.dto;

import com.example.clientes.model.Cliente;
import com.example.clientes.model.ClienteVersion;

import java.time.LocalDateTime;

public record ClienteResponse(Long clienteId, Long versionId, int numero, boolean activo,
                              String nombre, String apellidos,String taxId, String email, String telefono, String direccion,
                              LocalDateTime validoDesde) {
    public static ClienteResponse of(Cliente c, ClienteVersion v) {
        return new ClienteResponse(c.getId(), v.getId(), v.getNumero(), c.isActivo(), v.getNombre(),
                v.getApellidos(),v.getTaxId(), v.getEmail(), v.getTelefono(), v.getDireccion(), v.getValidoDesde());
    }
    }

