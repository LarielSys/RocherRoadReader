package com.daka.rocher.controller;

import com.daka.rocher.dto.ClientDTO;
import com.daka.rocher.dto.PageDTO;
import com.daka.rocher.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService, PagedResourcesAssembler<ClientDTO> pagedResourcesAssembler) {
        this.clientService = clientService;
    }

    @GetMapping
    public ResponseEntity<PageDTO<ClientDTO>> getAllClients(
            @RequestParam(name = "identifier", required = false) String identifier,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "rfc", required = false) String rfc,
            @RequestParam(name = "city", required = false) String city,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ClientDTO> page = clientService.findAll(identifier, name, rfc, city, pageable);
        return ResponseEntity.ok(PageDTO.fromPage(page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientDTO> getClientById(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ClientDTO> createClient(@Valid @RequestBody ClientDTO clientDTO) {
        ClientDTO createdClient = clientService.create(clientDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdClient.getId())
                .toUri();
        return ResponseEntity.created(location).body(createdClient);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDTO> updateClient(@PathVariable(name = "id") Long id, @Valid @RequestBody ClientDTO clientDTO) {
        return ResponseEntity.ok(clientService.update(id, clientDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable(name = "id") Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}