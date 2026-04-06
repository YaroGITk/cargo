package com.example.cargotransport.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cargotransport.dto.client.ClientDto;
import com.example.cargotransport.entity.ClientEntity;
import com.example.cargotransport.mapper.ClientMapper;
import com.example.cargotransport.repository.ClientRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    private ClientService service;

    @BeforeEach
    void setUp() {
        service = new ClientService(clientRepository, new ClientMapper());
    }

    @Test
    void getAll_shouldHideDeletedWhenIncludeDeletedFalse() {
        ClientEntity active = client(1L, false);
        ClientEntity deleted = client(2L, true);

        when(clientRepository.findAll()).thenReturn(List.of(active, deleted));
        List<ClientDto> result = service.getAll(false);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(1L);
    }

    @Test
    void archive_shouldMarkClientAsDeleted() {
        ClientEntity entity = client(10L, false);
        when(clientRepository.findById(10L)).thenReturn(Optional.of(entity));

        service.archive(10L);

        ArgumentCaptor<ClientEntity> captor = ArgumentCaptor.forClass(ClientEntity.class);
        verify(clientRepository).save(captor.capture());
        assertThat(captor.getValue().isDeleted()).isTrue();
    }

    @Test
    void restore_shouldMarkClientAsActive() {
        ClientEntity entity = client(11L, true);
        when(clientRepository.findById(11L)).thenReturn(Optional.of(entity));

        service.restore(11L);

        ArgumentCaptor<ClientEntity> captor = ArgumentCaptor.forClass(ClientEntity.class);
        verify(clientRepository).save(captor.capture());
        assertThat(captor.getValue().isDeleted()).isFalse();
    }

    private ClientEntity client(Long id, boolean deleted) {
        ClientEntity entity = new ClientEntity();
        entity.setId(id);
        entity.setName("Client");
        entity.setContactPerson("Person");
        entity.setPhone("+70000000000");
        entity.setDeleted(deleted);
        return entity;
    }
}
