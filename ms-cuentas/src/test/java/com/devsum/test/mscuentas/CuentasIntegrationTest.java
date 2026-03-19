package com.devsum.test.mscuentas;

import com.devsum.test.mscuentas.client.ClienteDTO;
import com.devsum.test.mscuentas.client.ClienteRestClient;
import com.devsum.test.mscuentas.dto.CuentaRequestDTO;
import com.devsum.test.mscuentas.dto.CuentaResponseDTO;
import com.devsum.test.mscuentas.dto.MovimientoRequestDTO;
import com.devsum.test.mscuentas.dto.MovimientoResponseDTO;
import com.devsum.test.mscuentas.dto.ReporteDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("ms-cuentas — Integration Tests (F6)")
class CuentasIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @MockBean
    ClienteRestClient clienteRestClient;

    @Autowired
    TestRestTemplate restTemplate;

    // ── Cuenta ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /cuentas — creates account and returns 201")
    void createCuenta_returns201() {
        CuentaRequestDTO req = CuentaRequestDTO.builder()
                .numeroCuenta("999001")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("500.00"))
                .estado(true)
                .clienteId(1L)
                .build();

        ResponseEntity<CuentaResponseDTO> response =
                restTemplate.postForEntity("/cuentas", req, CuentaResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getNumeroCuenta()).isEqualTo("999001");
    }

    @Test
    @DisplayName("GET /cuentas/{id} — returns existing account")
    void findCuentaById_returns200() {
        CuentaRequestDTO req = CuentaRequestDTO.builder()
                .numeroCuenta("999002")
                .tipoCuenta("Corriente")
                .saldoInicial(new BigDecimal("1000.00"))
                .estado(true)
                .clienteId(2L)
                .build();
        CuentaResponseDTO created =
                restTemplate.postForEntity("/cuentas", req, CuentaResponseDTO.class).getBody();

        ResponseEntity<CuentaResponseDTO> response =
                restTemplate.getForEntity("/cuentas/" + created.getId(), CuentaResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getNumeroCuenta()).isEqualTo("999002");
    }

    @Test
    @DisplayName("PUT /cuentas/{id} — full update returns 200")
    void updateCuenta_returns200() {
        CuentaRequestDTO req = CuentaRequestDTO.builder()
                .numeroCuenta("999003")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("200.00"))
                .estado(true)
                .clienteId(1L)
                .build();
        CuentaResponseDTO created =
                restTemplate.postForEntity("/cuentas", req, CuentaResponseDTO.class).getBody();

        CuentaRequestDTO update = CuentaRequestDTO.builder()
                .numeroCuenta("999003")
                .tipoCuenta("Corriente")
                .saldoInicial(new BigDecimal("200.00"))
                .estado(true)
                .clienteId(1L)
                .build();

        ResponseEntity<CuentaResponseDTO> response = restTemplate.exchange(
                "/cuentas/" + created.getId(), HttpMethod.PUT,
                new HttpEntity<>(update), CuentaResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTipoCuenta()).isEqualTo("Corriente");
    }

    @Test
    @DisplayName("PATCH /cuentas/{id} — partial update (estado) returns 200")
    void partialUpdateCuenta_returns200() {
        CuentaRequestDTO req = CuentaRequestDTO.builder()
                .numeroCuenta("999004")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("300.00"))
                .estado(true)
                .clienteId(1L)
                .build();
        CuentaResponseDTO created =
                restTemplate.postForEntity("/cuentas", req, CuentaResponseDTO.class).getBody();

        CuentaRequestDTO patch = new CuentaRequestDTO();
        patch.setEstado(false);

        ResponseEntity<CuentaResponseDTO> response = restTemplate.exchange(
                "/cuentas/" + created.getId(), HttpMethod.PATCH,
                new HttpEntity<>(patch), CuentaResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getEstado()).isFalse();
    }

    // ── Movimiento ────────────────────────────────────────────

    @Test
    @DisplayName("POST /movimientos — deposit registers correctly and returns 201")
    void createMovimiento_deposit_returns201() {
        CuentaRequestDTO cuentaReq = CuentaRequestDTO.builder()
                .numeroCuenta("999011")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("1000.00"))
                .estado(true)
                .clienteId(1L)
                .build();
        restTemplate.postForEntity("/cuentas", cuentaReq, CuentaResponseDTO.class);

        MovimientoRequestDTO movReq = MovimientoRequestDTO.builder()
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("500.00"))
                .numeroCuenta("999011")
                .build();

        ResponseEntity<MovimientoResponseDTO> response =
                restTemplate.postForEntity("/movimientos", movReq, MovimientoResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getSaldo()).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    @Test
    @DisplayName("POST /movimientos — withdrawal exceeding balance returns 400 'Saldo no disponible'")
    void createMovimiento_insufficientBalance_returns400() {
        CuentaRequestDTO cuentaReq = CuentaRequestDTO.builder()
                .numeroCuenta("999012")
                .tipoCuenta("Ahorros")
                .saldoInicial(BigDecimal.ZERO)
                .estado(true)
                .clienteId(1L)
                .build();
        restTemplate.postForEntity("/cuentas", cuentaReq, CuentaResponseDTO.class);

        MovimientoRequestDTO movReq = MovimientoRequestDTO.builder()
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-100.00"))
                .numeroCuenta("999012")
                .build();

        ResponseEntity<String> response =
                restTemplate.postForEntity("/movimientos", movReq, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Saldo no disponible");
    }

    @Test
    @DisplayName("GET /movimientos/{id} — returns movement")
    void findMovimientoById_returns200() {
        CuentaRequestDTO cuentaReq = CuentaRequestDTO.builder()
                .numeroCuenta("999013")
                .tipoCuenta("Corriente")
                .saldoInicial(new BigDecimal("500.00"))
                .estado(true)
                .clienteId(2L)
                .build();
        restTemplate.postForEntity("/cuentas", cuentaReq, CuentaResponseDTO.class);

        MovimientoRequestDTO movReq = MovimientoRequestDTO.builder()
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-100.00"))
                .numeroCuenta("999013")
                .build();
        MovimientoResponseDTO created =
                restTemplate.postForEntity("/movimientos", movReq, MovimientoResponseDTO.class).getBody();

        ResponseEntity<MovimientoResponseDTO> response =
                restTemplate.getForEntity("/movimientos/" + created.getId(), MovimientoResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getSaldo()).isEqualByComparingTo(new BigDecimal("400.00"));
    }

    // ── Reporte ───────────────────────────────────────────────

    @Test
    @DisplayName("GET /reportes — returns account statement for client")
    void getReporte_returns200() {
        when(clienteRestClient.findById(anyLong()))
                .thenReturn(Optional.of(new ClienteDTO(1L, "Jose Lema", "joselema", true)));

        CuentaRequestDTO cuentaReq = CuentaRequestDTO.builder()
                .numeroCuenta("999021")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("2000.00"))
                .estado(true)
                .clienteId(99L)
                .build();
        restTemplate.postForEntity("/cuentas", cuentaReq, CuentaResponseDTO.class);

        MovimientoRequestDTO movReq = MovimientoRequestDTO.builder()
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-500.00"))
                .numeroCuenta("999021")
                .build();
        restTemplate.postForEntity("/movimientos", movReq, MovimientoResponseDTO.class);

        ResponseEntity<List<ReporteDTO>> response = restTemplate.exchange(
                "/reportes?cliente=99&fechaInicio=2020-01-01&fechaFin=2099-12-31",
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<ReporteDTO>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();
        assertThat(response.getBody().get(0).getCliente()).isEqualTo("Jose Lema");
        assertThat(response.getBody().get(0).getSaldoDisponible())
                .isEqualByComparingTo(new BigDecimal("1500.00"));
    }
}
