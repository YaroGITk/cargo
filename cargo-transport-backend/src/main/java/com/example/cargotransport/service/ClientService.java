package com.example.cargotransport.service;

import com.example.cargotransport.dto.client.ClientDto;
import com.example.cargotransport.dto.client.ClientRequest;
import com.example.cargotransport.entity.ClientEntity;
import com.example.cargotransport.exception.NotFoundException;
import com.example.cargotransport.mapper.ClientMapper;
import com.example.cargotransport.repository.ClientRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Transactional(readOnly = true)
    public List<ClientDto> getAll(boolean includeDeleted) {
        var list = clientRepository.findAll();
        return list.stream()
                .filter(c -> includeDeleted || !c.isDeleted())
                .map(clientMapper::toDto)
                .toList();
    }

    @Transactional
    public ClientDto create(ClientRequest request) {
        var entity = new ClientEntity();
        entity.setName(request.name());
        entity.setContactPerson(request.contactPerson());
        entity.setPhone(request.phone());
        entity.setDeleted(false);
        return clientMapper.toDto(clientRepository.save(entity));
    }

    @Transactional
    public ClientDto update(Long id, ClientRequest request) {
        var entity = clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
        entity.setName(request.name());
        entity.setContactPerson(request.contactPerson());
        entity.setPhone(request.phone());
        return clientMapper.toDto(clientRepository.save(entity));
    }

    @Transactional
    public void softDelete(Long id) {
        archive(id);
    }

    @Transactional
    public void archive(Long id) {
        var entity = clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
        entity.setDeleted(true);
        clientRepository.save(entity);
    }

    @Transactional
    public void restore(Long id) {
        var entity = clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
        entity.setDeleted(false);
        clientRepository.save(entity);
    }
}
