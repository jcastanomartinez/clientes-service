package com.example.clientes.model;

import com.example.clientes.dto.ClienteRequest;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Audited;

import java.time.LocalDateTime;
import java.util.Objects;

@Data
@Entity
@Table(name = "cliente_versiones",
        uniqueConstraints = @UniqueConstraint(columnNames = {"cliente_id", "numero"}))
public class ClienteVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false, updatable = false) private Long clienteId;
    @Column(nullable = false, updatable = false) private int numero;
    @Column(nullable = false, length = 100, updatable = false) private String nombre;
    @Column(nullable = false, length = 100, updatable = false) private String apellidos;
    @Column(name = "tax_id", nullable = false, length = 150, updatable = false) private String taxId;
    @Column(length = 180, updatable = false) private String email;
    @Column(length = 30, updatable = false) private String telefono;
    @Column(length = 250, updatable = false) private String direccion;
    @Column(name = "valido_desde", nullable = false, updatable = false) private LocalDateTime validoDesde;
    @Column(name = "valido_hasta") private LocalDateTime validoHasta;   // única columna modificable

    protected ClienteVersion() {}

    // Recibe el request, no strings sueltos: así no se repite el lío de orden de argumentos
    public ClienteVersion(Long clienteId, int numero, ClienteRequest r, LocalDateTime desde) {
        this.clienteId = clienteId;
        this.numero = numero;
        this.apellidos=r.apellidos();
        this.nombre = r.nombre();
        this.taxId = r.taxId();
        this.email = r.email();
        this.telefono = r.telefono();
        this.direccion = r.direccion();
        this.validoDesde = desde;
    }

    public void cerrar(LocalDateTime hasta) { this.validoHasta = hasta; }

    public boolean mismosDatos(ClienteRequest r) {
        return Objects.equals(nombre, r.nombre()) && Objects.equals(apellidos,r.apellidos()) && Objects.equals(taxId, r.taxId())
                && Objects.equals(email, r.email()) && Objects.equals(telefono, r.telefono())
                && Objects.equals(direccion, r.direccion());
    }

}