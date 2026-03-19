package com.devsum.test.msclientes;

import com.devsum.test.msclientes.domain.Cliente;
import com.devsum.test.msclientes.dto.ClienteRequestDTO;
import com.devsum.test.msclientes.dto.ClienteResponseDTO;
import com.devsum.test.msclientes.exception.DuplicateResourceException;
import com.devsum.test.msclientes.exception.ResourceNotFoundException;
import com.devsum.test.msclientes.repository.ClienteRepository;
import com.devsum.test.msclientes.service.ClienteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cliente — Unit Tests (F5)")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente cliente;
    private ClienteRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Jose Lema");
        cliente.setGenero("Masculino");
        cliente.setEdad(35);
        cliente.setIdentificacion("1001");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("098254785");
        cliente.setClienteid("joselema");
        cliente.setContrasena("1234");
        cliente.setEstado(true);

        requestDTO = ClienteRequestDTO.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(35)
                .identificacion("1001")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .clienteid("joselema")
                .contrasena("1234")
                .estado(true)
                .build();
    }

    @Test
    @DisplayName("findAll — returns all clients")
    void findAll_returnsAllClients() {
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));

        List<ClienteResponseDTO> result = clienteService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("Jose Lema");
        assertThat(result.get(0).getClienteid()).isEqualTo("joselema");
    }

    @Test
    @DisplayName("findById — returns client when found")
    void findById_returnsClient_whenFound() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        ClienteResponseDTO result = clienteService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNombre()).isEqualTo("Jose Lema");
    }

    @Test
    @DisplayName("findById — throws ResourceNotFoundException when not found")
    void findById_throwsNotFound_whenMissing() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create — saves and returns new client")
    void create_savesAndReturnsClient() {
        when(clienteRepository.existsByClienteid(anyString())).thenReturn(false);
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        ClienteResponseDTO result = clienteService.create(requestDTO);

        assertThat(result.getNombre()).isEqualTo("Jose Lema");
        assertThat(result.getEstado()).isTrue();
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("create — throws DuplicateResourceException when clienteid exists")
    void create_throwsDuplicate_whenClienteidExists() {
        when(clienteRepository.existsByClienteid("joselema")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.create(requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("joselema");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete — removes client when found")
    void delete_removesClient_whenFound() {
        when(clienteRepository.existsById(1L)).thenReturn(true);

        clienteService.delete(1L);

        verify(clienteRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("delete — throws ResourceNotFoundException when not found")
    void delete_throwsNotFound_whenMissing() {
        when(clienteRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> clienteService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("partialUpdate — updates only provided fields")
    void partialUpdate_updatesOnlyProvidedFields() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        ClienteRequestDTO patch = new ClienteRequestDTO();
        patch.setEstado(false);

        ClienteResponseDTO result = clienteService.partialUpdate(1L, patch);

        verify(clienteRepository).save(argThat(c -> !c.getEstado()));
    }
}
