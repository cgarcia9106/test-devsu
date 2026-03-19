package com.devsum.test.mscuentas.repository;

import com.devsum.test.mscuentas.domain.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaId(Long cuentaId);

    @Query("""
            SELECT m FROM Movimiento m
            JOIN m.cuenta c
            WHERE c.clienteId = :clienteId
              AND m.fecha BETWEEN :fechaInicio AND :fechaFin
            ORDER BY m.fecha DESC
            """)
    List<Movimiento> findByClienteIdAndFechaBetween(
            @Param("clienteId") Long clienteId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT m FROM Movimiento m JOIN m.cuenta c WHERE c.clienteId = :clienteId ORDER BY m.fecha DESC")
    List<Movimiento> findByClienteId(@Param("clienteId") Long clienteId);
}
