package com.devsum.test.mscuentas.service;

import com.devsum.test.mscuentas.dto.CuentaRequestDTO;
import com.devsum.test.mscuentas.dto.CuentaResponseDTO;

import java.util.List;

public interface CuentaService {

    List<CuentaResponseDTO> findAll();

    CuentaResponseDTO findById(Long id);

    CuentaResponseDTO create(CuentaRequestDTO request);

    CuentaResponseDTO update(Long id, CuentaRequestDTO request);

    CuentaResponseDTO partialUpdate(Long id, CuentaRequestDTO request);
}
