package com.devsum.test.mscuentas.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClienteRestClient {

    private final RestTemplate restTemplate;

    @Value("${ms-clientes.url}")
    private String msClientesUrl;

    public Optional<ClienteDTO> findById(Long clienteId) {
        try {
            ClienteDTO cliente = restTemplate.getForObject(
                    msClientesUrl + "/clientes/{id}", ClienteDTO.class, clienteId);
            return Optional.ofNullable(cliente);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Cliente {} not found in ms-clientes", clienteId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error calling ms-clientes for clienteId={}: {}", clienteId, e.getMessage());
            return Optional.empty();
        }
    }
}
