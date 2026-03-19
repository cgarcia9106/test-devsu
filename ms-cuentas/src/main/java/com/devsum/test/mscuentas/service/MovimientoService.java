package com.devsum.test.mscuentas.service;

import com.devsum.test.mscuentas.dto.MovimientoRequestDTO;
import com.devsum.test.mscuentas.dto.MovimientoResponseDTO;

import java.util.List;

public interface MovimientoService {

    List<MovimientoResponseDTO> findAll();

    MovimientoResponseDTO findById(Long id);

    MovimientoResponseDTO create(MovimientoRequestDTO request);

    MovimientoResponseDTO update(Long id, MovimientoRequestDTO request);

    MovimientoResponseDTO partialUpdate(Long id, MovimientoRequestDTO request);
}
