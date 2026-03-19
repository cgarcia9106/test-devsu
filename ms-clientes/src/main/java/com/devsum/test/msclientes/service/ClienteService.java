package com.devsum.test.msclientes.service;

import com.devsum.test.msclientes.dto.ClienteRequestDTO;
import com.devsum.test.msclientes.dto.ClienteResponseDTO;

import java.util.List;

public interface ClienteService {

    List<ClienteResponseDTO> findAll();

    ClienteResponseDTO findById(Long id);

    ClienteResponseDTO create(ClienteRequestDTO request);

    ClienteResponseDTO update(Long id, ClienteRequestDTO request);

    ClienteResponseDTO partialUpdate(Long id, ClienteRequestDTO request);

    void delete(Long id);
}
