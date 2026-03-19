package com.devsum.test.mscuentas.service;

import com.devsum.test.mscuentas.domain.Cuenta;
import com.devsum.test.mscuentas.domain.Movimiento;
import com.devsum.test.mscuentas.dto.MovimientoRequestDTO;
import com.devsum.test.mscuentas.dto.MovimientoResponseDTO;
import com.devsum.test.mscuentas.exception.InsufficientBalanceException;
import com.devsum.test.mscuentas.exception.ResourceNotFoundException;
import com.devsum.test.mscuentas.repository.CuentaRepository;
import com.devsum.test.mscuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> findAll() {
        return movimientoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponseDTO findById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public MovimientoResponseDTO create(MovimientoRequestDTO request) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(request.getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada: " + request.getNumeroCuenta()));

        List<Movimiento> movimientos = movimientoRepository.findByCuentaId(cuenta.getId());

        BigDecimal saldoActual = cuenta.getSaldoInicial()
                .add(movimientos.stream()
                        .map(Movimiento::getValor)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));

        if (saldoActual.add(request.getValor()).compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientBalanceException();
        }

        Movimiento m = new Movimiento();
        m.setFecha(LocalDateTime.now());
        m.setTipoMovimiento(request.getTipoMovimiento());
        m.setValor(request.getValor());
        m.setSaldo(saldoActual.add(request.getValor()));
        m.setCuenta(cuenta);

        return toResponse(movimientoRepository.save(m));
    }

    @Override
    @Transactional
    public MovimientoResponseDTO update(Long id, MovimientoRequestDTO request) {
        Movimiento m = findOrThrow(id);
        m.setTipoMovimiento(request.getTipoMovimiento());
        m.setValor(request.getValor());
        return toResponse(movimientoRepository.save(m));
    }

    @Override
    @Transactional
    public MovimientoResponseDTO partialUpdate(Long id, MovimientoRequestDTO request) {
        Movimiento m = findOrThrow(id);
        if (request.getTipoMovimiento() != null) m.setTipoMovimiento(request.getTipoMovimiento());
        if (request.getValor()          != null) m.setValor(request.getValor());
        return toResponse(movimientoRepository.save(m));
    }

    // ── Helpers ───────────────────────────────────────────────

    private Movimiento findOrThrow(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimiento no encontrado con id: " + id));
    }

    private MovimientoResponseDTO toResponse(Movimiento m) {
        return MovimientoResponseDTO.builder()
                .id(m.getId())
                .fecha(m.getFecha())
                .tipoMovimiento(m.getTipoMovimiento())
                .valor(m.getValor())
                .saldo(m.getSaldo())
                .numeroCuenta(m.getCuenta().getNumeroCuenta())
                .build();
    }
}
