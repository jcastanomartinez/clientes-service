package com.example.clientes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 100) Long id,
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Size(max = 150) String taxId,
        @Email @Size(max = 180) String email,
        @Size(max = 30) String telefono,
        @Size(max = 250) String direccion) {

}
