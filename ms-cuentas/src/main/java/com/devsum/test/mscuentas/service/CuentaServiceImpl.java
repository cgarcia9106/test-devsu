package com.devsum.test.mscuentas.service;

import com.devsum.test.mscuentas.domain.Cuenta;
import com.devsum.test.mscuentas.dto.CuentaRequestDTO;
import com.devsum.test.mscuentas.dto.CuentaResponseDTO;
import com.devsum.test.mscuentas.exception.DuplicateResourceException;
import com.devsum.test.mscuentas.exception.ResourceNotFoundException;
import com.devsum.test.mscuentas.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponseDTO> findAll() {
        return cuentaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponseDTO findById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public CuentaResponseDTO create(CuentaRequestDTO request) {
        if (cuentaRepository.existsByNumeroCuenta(request.getNumeroCuenta())) {
            throw new DuplicateResourceException(
                    "Ya existe una cuenta con número: " + request.getNumeroCuenta());
        }
        return toResponse(cuentaRepository.save(toEntity(new Cuenta(), request)));
    }

    @Override
    @Transactional
    public CuentaResponseDTO update(Long id, CuentaRequestDTO request) {
        Cuenta cuenta = findOrThrow(id);
        validateUniqueness(id, request);
        return toResponse(cuentaRepository.save(toEntity(cuenta, request)));
    }

    @Override
    @Transactional
    public CuentaResponseDTO partialUpdate(Long id, CuentaRequestDTO request) {
        Cuenta cuenta = findOrThrow(id);

        if (request.getTipoCuenta()   != null) cuenta.setTipoCuenta(request.getTipoCuenta());
        if (request.getSaldoInicial() != null) cuenta.setSaldoInicial(request.getSaldoInicial());
        if (request.getEstado()       != null) cuenta.setEstado(request.getEstado());
        if (request.getClienteId()    != null) cuenta.setClienteId(request.getClienteId());

        if (request.getNumeroCuenta() != null &&
                !request.getNumeroCuenta().equals(cuenta.getNumeroCuenta())) {
            if (cuentaRepository.existsByNumeroCuenta(request.getNumeroCuenta())) {
                throw new DuplicateResourceException(
                        "Ya existe una cuenta con número: " + request.getNumeroCuenta());
            }
            cuenta.setNumeroCuenta(request.getNumeroCuenta());
        }

        return toResponse(cuentaRepository.save(cuenta));
    }

    // ── Helpers ───────────────────────────────────────────────

    private Cuenta findOrThrow(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada con id: " + id));
    }

    private void validateUniqueness(Long id, CuentaRequestDTO request) {
        cuentaRepository.findByNumeroCuenta(request.getNumeroCuenta())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> {
                    throw new DuplicateResourceException(
                            "Ya existe una cuenta con número: " + request.getNumeroCuenta());
                });
    }

    private Cuenta toEntity(Cuenta cuenta, CuentaRequestDTO dto) {
        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        cuenta.setEstado(dto.getEstado() != null ? dto.getEstado() : true);
        cuenta.setClienteId(dto.getClienteId());
        return cuenta;
    }

    private CuentaResponseDTO toResponse(Cuenta c) {
        return CuentaResponseDTO.builder()
                .id(c.getId())
                .numeroCuenta(c.getNumeroCuenta())
                .tipoCuenta(c.getTipoCuenta())
                .saldoInicial(c.getSaldoInicial())
                .estado(c.getEstado())
                .clienteId(c.getClienteId())
                .build();
    }
}
