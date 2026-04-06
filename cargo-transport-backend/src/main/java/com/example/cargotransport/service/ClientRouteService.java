package com.example.cargotransport.service;

import com.example.cargotransport.dto.route.ClientRouteDto;
import com.example.cargotransport.dto.route.ClientRouteRequest;
import com.example.cargotransport.entity.enums.RouteStatus;
import com.example.cargotransport.exception.BusinessValidationException;
import com.example.cargotransport.exception.NotFoundException;
import com.example.cargotransport.mapper.ClientRouteMapper;
import com.example.cargotransport.repository.ClientRepository;
import com.example.cargotransport.repository.ClientRouteRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientRouteService {

    private final ClientRouteRepository routeRepository;
    private final ClientRepository clientRepository;
    private final ClientRouteMapper mapper;

    @Transactional(readOnly = true)
    public List<ClientRouteDto> getByClient(Long clientId, boolean onlyActive) {
        List<com.example.cargotransport.entity.ClientRouteEntity> routes = onlyActive
                ? routeRepository.findAllByClientIdAndStatusOrderByRouteNameAsc(clientId, RouteStatus.ACTIVE)
                : routeRepository.findAllByClientIdOrderByRouteNameAsc(clientId);
        return routes.stream().map(mapper::toDto).toList();
    }

    @Transactional
    public ClientRouteDto create(ClientRouteRequest request) {
        var client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
        if (client.isDeleted()) {
            throw new BusinessValidationException("Нельзя добавить маршрут для удаленного клиента");
        }
        var route = new com.example.cargotransport.entity.ClientRouteEntity();
        route.setClient(client);
        route.setRouteName(request.routeName());
        route.setDistance(request.distance());
        route.setBasePayment(request.basePayment());
        route.setStatus(RouteStatus.ACTIVE);
        return mapper.toDto(routeRepository.save(route));
    }

    @Transactional
    public ClientRouteDto update(Long id, ClientRouteRequest request) {
        var route = routeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Маршрут не найден"));
        var client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
        if (client.isDeleted()) {
            throw new BusinessValidationException("Нельзя связать маршрут с удаленным клиентом");
        }
        route.setClient(client);
        route.setRouteName(request.routeName());
        route.setDistance(request.distance());
        route.setBasePayment(request.basePayment());
        return mapper.toDto(routeRepository.save(route));
    }

    @Transactional
    public ClientRouteDto archive(Long id) {
        var route = routeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Маршрут не найден"));
        route.setStatus(RouteStatus.ARCHIVED);
        return mapper.toDto(routeRepository.save(route));
    }
}
