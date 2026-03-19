package com.devsum.test.msclientes.repository;

import com.devsum.test.msclientes.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByClienteid(String clienteid);

    boolean existsByClienteid(String clienteid);

    boolean existsByIdentificacion(String identificacion);
}
