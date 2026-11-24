package com.example.clientes.repository;

import com.example.clientes.model.ClienteVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClienteVersionRepository extends JpaRepository<ClienteVersion, Long> {

    Optional<ClienteVersion> findByClienteIdAndValidoHastaIsNull(Long clienteId);

    List<ClienteVersion> findByValidoHastaIsNull();

    boolean existsByEmailIgnoreCaseAndValidoHastaIsNull(String email);

    Optional<ClienteVersion> findByEmailIgnoreCaseAndValidoHastaIsNull(String email);
}