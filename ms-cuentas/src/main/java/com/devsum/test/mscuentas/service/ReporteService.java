package com.devsum.test.mscuentas.service;

import com.devsum.test.mscuentas.dto.ReporteDTO;

import java.time.LocalDate;
import java.util.List;

public interface ReporteService {

    List<ReporteDTO> getReporte(Long clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}
