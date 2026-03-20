package com.daka.rocher.service;

import com.daka.rocher.dto.ClientDTO;
import com.daka.rocher.mappers.ClientMapper;
import com.daka.rocher.models.Client;
import com.daka.rocher.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientService clientService;

    private Client client;
    private ClientDTO clientDTO;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        // Initialize test data
        client = new Client();
        client.setId(1L);
        client.setIdentifier("CLI001");
        client.setName("Test Client");
        client.setRfc("XAXX010101000");
        client.setCity("Mexico City");

        clientDTO = new ClientDTO();
        clientDTO.setId(1L);
        clientDTO.setIdentifier("CLI001");
        clientDTO.setName("Test Client");
        clientDTO.setRfc("XAXX010101000");
        clientDTO.setCity("Mexico City");

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void findAll_WithAllFilters_ShouldReturnPagedResults() {
        // Given
        List<Client> clients = Arrays.asList(client);
        Page<Client> clientPage = new PageImpl<>(clients, pageable, 1);

        when(clientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(clientPage);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        Page<ClientDTO> result = clientService.findAll("CLI001", "Test Client",
                "XAXX010101000", "Mexico City", pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(clientDTO, result.getContent().get(0));

        verify(clientRepository).findAll(any(Specification.class), eq(pageable));
        verify(clientMapper).toDTO(client);
    }

    @Test
    void findAll_WithSomeFilters_ShouldReturnPagedResults() {
        // Given
        List<Client> clients = Arrays.asList(client);
        Page<Client> clientPage = new PageImpl<>(clients, pageable, 1);

        when(clientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(clientPage);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        Page<ClientDTO> result = clientService.findAll("CLI001", null, null, "Mexico City", pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(clientDTO, result.getContent().get(0));

        verify(clientRepository).findAll(any(Specification.class), eq(pageable));
        verify(clientMapper).toDTO(client);
    }

    @Test
    void findAll_WithNullFilters_ShouldReturnPagedResults() {
        // Given
        List<Client> clients = Arrays.asList(client);
        Page<Client> clientPage = new PageImpl<>(clients, pageable, 1);

        when(clientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(clientPage);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        Page<ClientDTO> result = clientService.findAll(null, null, null, null, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(clientDTO, result.getContent().get(0));

        verify(clientRepository).findAll(any(Specification.class), eq(pageable));
        verify(clientMapper).toDTO(client);
    }

    @Test
    void findAll_EmptyResults_ShouldReturnEmptyPage() {
        // Given
        Page<Client> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(clientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(emptyPage);

        // When
        Page<ClientDTO> result = clientService.findAll("NONEXISTENT", null, null, null, pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());

        verify(clientRepository).findAll(any(Specification.class), eq(pageable));
        verify(clientMapper, never()).toDTO(any());
    }

    @Test
    void findAll_MultipleClients_ShouldReturnAllMappedClients() {
        // Given
        Client client2 = new Client();
        client2.setId(2L);
        client2.setIdentifier("CLI002");
        client2.setName("Test Client 2");

        ClientDTO clientDTO2 = new ClientDTO();
        clientDTO2.setId(2L);
        clientDTO2.setIdentifier("CLI002");
        clientDTO2.setName("Test Client 2");

        List<Client> clients = Arrays.asList(client, client2);
        Page<Client> clientPage = new PageImpl<>(clients, pageable, 2);

        when(clientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(clientPage);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);
        when(clientMapper.toDTO(client2)).thenReturn(clientDTO2);

        // When
        Page<ClientDTO> result = clientService.findAll(null, null, null, null, pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());

        verify(clientRepository).findAll(any(Specification.class), eq(pageable));
        verify(clientMapper).toDTO(client);
        verify(clientMapper).toDTO(client2);
    }

    @Test
    void findById_ExistingId_ShouldReturnClientDTO() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        ClientDTO result = clientService.findById(1L);

        // Then
        assertNotNull(result);
        assertEquals(clientDTO, result);
        assertEquals(1L, result.getId());
        assertEquals("CLI001", result.getIdentifier());
        assertEquals("Test Client", result.getName());

        verify(clientRepository).findById(1L);
        verify(clientMapper).toDTO(client);
    }

    @Test
    void findById_NonExistingId_ShouldThrowRuntimeException() {
        // Given
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clientService.findById(999L));

        assertEquals("Client not found", exception.getMessage());
        verify(clientRepository).findById(999L);
        verify(clientMapper, never()).toDTO(any());
    }

    @Test
    void findById_NullId_ShouldCallRepository() {
        // Given
        when(clientRepository.findById(null)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clientService.findById(null));

        assertEquals("Client not found", exception.getMessage());
        verify(clientRepository).findById(null);
    }

    @Test
    void create_ValidClientDTO_ShouldReturnCreatedClientDTO() {
        // Given
        when(clientMapper.toEntity(clientDTO)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        ClientDTO result = clientService.create(clientDTO);

        // Then
        assertNotNull(result);
        assertEquals(clientDTO, result);
        assertEquals("CLI001", result.getIdentifier());
        assertEquals("Test Client", result.getName());

        verify(clientMapper).toEntity(clientDTO);
        verify(clientRepository).save(client);
        verify(clientMapper).toDTO(client);
    }

    @Test
    void create_ClientDTOWithNullFields_ShouldStillCreate() {
        // Given
        ClientDTO clientDTOWithNulls = new ClientDTO();
        clientDTOWithNulls.setName("Client with nulls");

        Client clientWithNulls = new Client();
        clientWithNulls.setName("Client with nulls");

        when(clientMapper.toEntity(clientDTOWithNulls)).thenReturn(clientWithNulls);
        when(clientRepository.save(clientWithNulls)).thenReturn(clientWithNulls);
        when(clientMapper.toDTO(clientWithNulls)).thenReturn(clientDTOWithNulls);

        // When
        ClientDTO result = clientService.create(clientDTOWithNulls);

        // Then
        assertNotNull(result);
        assertEquals("Client with nulls", result.getName());

        verify(clientMapper).toEntity(clientDTOWithNulls);
        verify(clientRepository).save(clientWithNulls);
        verify(clientMapper).toDTO(clientWithNulls);
    }

    @Test
    void create_NullClientDTO_ShouldHandleGracefully() {
        // Given
        when(clientMapper.toEntity(null)).thenReturn(new Client());
        when(clientRepository.save(any(Client.class))).thenReturn(new Client());
        when(clientMapper.toDTO(any(Client.class))).thenReturn(new ClientDTO());

        // When
        ClientDTO result = clientService.create(null);

        // Then
        assertNotNull(result);
        verify(clientMapper).toEntity(null);
        verify(clientRepository).save(any(Client.class));
        verify(clientMapper).toDTO(any(Client.class));
    }

    @Test
    void update_ExistingClient_ShouldReturnUpdatedClientDTO() {
        // Given
        ClientDTO updatedClientDTO = new ClientDTO();
        updatedClientDTO.setId(1L);
        updatedClientDTO.setIdentifier("CLI001-UPDATED");
        updatedClientDTO.setName("Updated Client");
        updatedClientDTO.setRfc("XAXX010101001");
        updatedClientDTO.setCity("Updated City");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toDTO(client)).thenReturn(updatedClientDTO);

        // When
        ClientDTO result = clientService.update(1L, updatedClientDTO);

        // Then
        assertNotNull(result);
        assertEquals(updatedClientDTO, result);
        assertEquals("CLI001-UPDATED", result.getIdentifier());
        assertEquals("Updated Client", result.getName());

        verify(clientRepository).findById(1L);
        verify(clientMapper).updateEntity(client, updatedClientDTO);
        verify(clientRepository).save(client);
        verify(clientMapper).toDTO(client);
    }

    @Test
    void update_NonExistingClient_ShouldThrowRuntimeException() {
        // Given
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clientService.update(999L, clientDTO));

        assertEquals("Client not found", exception.getMessage());
        verify(clientRepository).findById(999L);
        verify(clientMapper, never()).updateEntity(any(), any());
        verify(clientRepository, never()).save(any());
    }

    @Test
    void update_NullClientDTO_ShouldCallUpdateEntity() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        ClientDTO result = clientService.update(1L, null);

        // Then
        assertNotNull(result);
        verify(clientRepository).findById(1L);
        verify(clientMapper).updateEntity(client, null);
        verify(clientRepository).save(client);
        verify(clientMapper).toDTO(client);
    }

    @Test
    void update_PartialUpdate_ShouldUpdateOnlyProvidedFields() {
        // Given
        ClientDTO partialUpdateDTO = new ClientDTO();
        partialUpdateDTO.setName("Partially Updated Name");
        // Other fields remain null

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        // When
        ClientDTO result = clientService.update(1L, partialUpdateDTO);

        // Then
        assertNotNull(result);
        verify(clientRepository).findById(1L);
        verify(clientMapper).updateEntity(client, partialUpdateDTO);
        verify(clientRepository).save(client);
        verify(clientMapper).toDTO(client);
    }

    @Test
    void delete_ExistingId_ShouldCallRepositoryDelete() {
        // When
        clientService.delete(1L);

        // Then
        verify(clientRepository).deleteById(1L);
    }

    @Test
    void delete_NonExistingId_ShouldStillCallRepositoryDelete() {
        // When
        clientService.delete(999L);

        // Then
        verify(clientRepository).deleteById(999L);
    }

    @Test
    void delete_NullId_ShouldCallRepositoryDelete() {
        // When
        clientService.delete(null);

        // Then
        verify(clientRepository).deleteById(null);
    }

    @Test
    void delete_MultipleDeletes_ShouldCallRepositoryForEach() {
        // When
        clientService.delete(1L);
        clientService.delete(2L);
        clientService.delete(3L);

        // Then
        verify(clientRepository).deleteById(1L);
        verify(clientRepository).deleteById(2L);
        verify(clientRepository).deleteById(3L);
    }
}