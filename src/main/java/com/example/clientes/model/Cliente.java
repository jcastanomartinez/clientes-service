package com.example.clientes.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity @Table(name = "clientes")
public class Cliente {


    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name="direccion")
    private String direccion;

    @Column(name="apellidos")
    private String apellidos;

    @Column(name="email")
    private String email;

    @Column(name="nombre")
    private String nombre;

    @Column(name="telefono")
    private String telefono;

    @Column(name="tax_id")
    private String taxId;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @Column(name = "actualizado_en", nullable = false, updatable = false)
    private LocalDateTime actualizadoEn = LocalDateTime.now();


    public Long getId() { return id; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}