package com.daka.rocher.service;

import com.daka.rocher.dto.ClientDTO;
import com.daka.rocher.mappers.ClientMapper;
import com.daka.rocher.models.Client;
import com.daka.rocher.repository.ClientRepository;
import com.daka.rocher.specification.ClientSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Transactional(readOnly = true)
    public Page<ClientDTO> findAll(String identifier, String name, String rfc, String city, Pageable pageable) {
        Specification<Client> spec = Specification
                .where(ClientSpecification.withIdentifier(identifier))
                .and(ClientSpecification.withName(name))
                .and(ClientSpecification.withRfc(rfc))
                .and(ClientSpecification.withCity(city));

        return clientRepository.findAll(spec, pageable)
                .map(clientMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public ClientDTO findById(Long id) {
        return clientMapper.toDTO(clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found")));
    }

    @Transactional
    public ClientDTO create(ClientDTO clientDTO) {
        Client client = clientMapper.toEntity(clientDTO);
        return clientMapper.toDTO(clientRepository.save(client));
    }

    @Transactional
    public ClientDTO update(Long id, ClientDTO clientDTO) {
        Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        clientMapper.updateEntity(existingClient, clientDTO);
        return clientMapper.toDTO(clientRepository.save(existingClient));
    }

    @Transactional
    public void delete(Long id) {
        clientRepository.deleteById(id);
    }
}