package com.devsum.test.mscuentas.service;

import com.devsum.test.mscuentas.client.ClienteRestClient;
import com.devsum.test.mscuentas.domain.Movimiento;
import com.devsum.test.mscuentas.dto.ReporteDTO;
import com.devsum.test.mscuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final MovimientoRepository movimientoRepository;
    private final ClienteRestClient clienteRestClient;

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getReporte(Long clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Movimiento> movimientos = movimientoRepository.findByClienteIdAndFechaBetween(
                clienteId,
                fechaInicio.atStartOfDay(),
                fechaFin.atTime(23, 59, 59));

        String nombreCliente = clienteRestClient.findById(clienteId)
                .map(c -> c.getNombre())
                .orElse("Cliente " + clienteId);

        return movimientos.stream()
                .map(m -> ReporteDTO.builder()
                        .fecha(m.getFecha())
                        .cliente(nombreCliente)
                        .numeroCuenta(m.getCuenta().getNumeroCuenta())
                        .tipo(m.getCuenta().getTipoCuenta())
                        .saldoInicial(m.getCuenta().getSaldoInicial())
                        .estado(m.getCuenta().getEstado())
                        .movimiento(m.getValor())
                        .saldoDisponible(m.getSaldo())
                        .build())
                .collect(Collectors.toList());
    }
}
