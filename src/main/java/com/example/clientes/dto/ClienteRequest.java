package com.example.clientes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    String nombre,

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 150, message = "Los apellidos no pueden superar 150 caracteres")
    String apellidos,

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 180, message = "El email no puede superar 180 caracteres")
    String email,

    @Size(max = 30, message = "El teléfono no puede superar 30 caracteres")
    String telefono,

    @Size(max = 250, message = "La dirección no puede superar 250 caracteres")
    String direccion,

    String taxId
) {
}
