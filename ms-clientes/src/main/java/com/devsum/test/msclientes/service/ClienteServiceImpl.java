package com.devsum.test.msclientes.service;

import com.devsum.test.msclientes.domain.Cliente;
import com.devsum.test.msclientes.dto.ClienteRequestDTO;
import com.devsum.test.msclientes.dto.ClienteResponseDTO;
import com.devsum.test.msclientes.exception.DuplicateResourceException;
import com.devsum.test.msclientes.exception.ResourceNotFoundException;
import com.devsum.test.msclientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> findAll() {
        return clienteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO findById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public ClienteResponseDTO create(ClienteRequestDTO request) {
        if (clienteRepository.existsByClienteid(request.getClienteid())) {
            throw new DuplicateResourceException(
                    "Ya existe un cliente con clienteid: " + request.getClienteid());
        }
        if (clienteRepository.existsByIdentificacion(request.getIdentificacion())) {
            throw new DuplicateResourceException(
                    "Ya existe un cliente con identificacion: " + request.getIdentificacion());
        }

        Cliente cliente = toEntity(new Cliente(), request);
        return toResponse(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponseDTO update(Long id, ClienteRequestDTO request) {
        Cliente cliente = findOrThrow(id);
        validateUniqueness(id, request);
        toEntity(cliente, request);
        return toResponse(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponseDTO partialUpdate(Long id, ClienteRequestDTO request) {
        Cliente cliente = findOrThrow(id);

        if (request.getNombre()       != null) cliente.setNombre(request.getNombre());
        if (request.getGenero()       != null) cliente.setGenero(request.getGenero());
        if (request.getEdad()         != null) cliente.setEdad(request.getEdad());
        if (request.getDireccion()    != null) cliente.setDireccion(request.getDireccion());
        if (request.getTelefono()     != null) cliente.setTelefono(request.getTelefono());
        if (request.getContrasena()   != null) cliente.setContrasena(request.getContrasena());
        if (request.getEstado()       != null) cliente.setEstado(request.getEstado());

        if (request.getClienteid() != null &&
                !request.getClienteid().equals(cliente.getClienteid())) {
            if (clienteRepository.existsByClienteid(request.getClienteid())) {
                throw new DuplicateResourceException(
                        "Ya existe un cliente con clienteid: " + request.getClienteid());
            }
            cliente.setClienteid(request.getClienteid());
        }

        if (request.getIdentificacion() != null &&
                !request.getIdentificacion().equals(cliente.getIdentificacion())) {
            if (clienteRepository.existsByIdentificacion(request.getIdentificacion())) {
                throw new DuplicateResourceException(
                        "Ya existe un cliente con identificacion: " + request.getIdentificacion());
            }
            cliente.setIdentificacion(request.getIdentificacion());
        }

        return toResponse(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente no encontrado con id: " + id);
        }
        clienteRepository.deleteById(id);
    }

    // ── Helpers ───────────────────────────────────────────────

    private Cliente findOrThrow(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con id: " + id));
    }

    private void validateUniqueness(Long id, ClienteRequestDTO request) {
        clienteRepository.findByClienteid(request.getClienteid())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> {
                    throw new DuplicateResourceException(
                            "Ya existe un cliente con clienteid: " + request.getClienteid());
                });
    }

    private Cliente toEntity(Cliente cliente, ClienteRequestDTO dto) {
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setClienteid(dto.getClienteid());
        cliente.setContrasena(dto.getContrasena());
        cliente.setEstado(dto.getEstado() != null ? dto.getEstado() : true);
        return cliente;
    }

    private ClienteResponseDTO toResponse(Cliente c) {
        return ClienteResponseDTO.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .genero(c.getGenero())
                .edad(c.getEdad())
                .identificacion(c.getIdentificacion())
                .direccion(c.getDireccion())
                .telefono(c.getTelefono())
                .clienteid(c.getClienteid())
                .estado(c.getEstado())
                .build();
    }
}
