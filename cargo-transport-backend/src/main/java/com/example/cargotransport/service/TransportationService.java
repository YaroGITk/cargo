package com.example.cargotransport.service;

import com.example.cargotransport.dto.common.PageResponse;
import com.example.cargotransport.dto.common.PageResponseFactory;
import com.example.cargotransport.dto.transportation.TransportationCreateRequest;
import com.example.cargotransport.dto.transportation.TransportationDto;
import com.example.cargotransport.dto.transportation.TransportationFilter;
import com.example.cargotransport.entity.TransportationDriverEntity;
import com.example.cargotransport.entity.TransportationEntity;
import com.example.cargotransport.entity.enums.RouteStatus;
import com.example.cargotransport.exception.BusinessValidationException;
import com.example.cargotransport.exception.NotFoundException;
import com.example.cargotransport.mapper.TransportationMapper;
import com.example.cargotransport.repository.ClientRepository;
import com.example.cargotransport.repository.ClientRouteRepository;
import com.example.cargotransport.repository.DriverRepository;
import com.example.cargotransport.repository.TransportationDriverRepository;
import com.example.cargotransport.repository.TransportationRepository;
import com.example.cargotransport.validation.ValidationUtils;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransportationService {

    private final TransportationRepository transportationRepository;
    private final TransportationDriverRepository transportationDriverRepository;
    private final ClientRepository clientRepository;
    private final ClientRouteRepository routeRepository;
    private final DriverRepository driverRepository;
    private final TransportationMapper mapper;
    private final PaginationService paginationService;

    @Transactional
    public TransportationDto create(TransportationCreateRequest request) {
        ValidationUtils.validatePeriod(request.departureDate(), request.arrivalDate(), "Дата прибытия не может быть раньше даты отправки");

        var client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
        if (client.isDeleted()) {
            throw new BusinessValidationException("Нельзя создать перевозку для удаленного клиента");
        }
        var route = routeRepository.findById(request.routeId())
                .orElseThrow(() -> new NotFoundException("Маршрут не найден"));

        if (!route.getClient().getId().equals(client.getId())) {
            throw new BusinessValidationException("Маршрут не принадлежит выбранному клиенту");
        }
        if (route.getStatus() != RouteStatus.ACTIVE) {
            throw new BusinessValidationException("Нельзя использовать архивный маршрут в новой перевозке");
        }

        Set<Long> uniqueDriverIds = new LinkedHashSet<>(request.driverIds());
        if (uniqueDriverIds.isEmpty()) {
            throw new BusinessValidationException("Нужно выбрать хотя бы одного водителя");
        }

        TransportationEntity transportation = new TransportationEntity();
        transportation.setClient(client);
        transportation.setRoute(route);
        transportation.setDepartureDate(request.departureDate());
        transportation.setArrivalDate(request.arrivalDate());
        transportation.setPremium(request.premium());
        transportation = transportationRepository.save(transportation);

        List<String> driverNames = new ArrayList<>();
        for (Long driverId : uniqueDriverIds) {
            var driver = driverRepository.findById(driverId)
                    .orElseThrow(() -> new NotFoundException("Водитель не найден: " + driverId));
            TransportationDriverEntity link = new TransportationDriverEntity();
            link.setTransportation(transportation);
            link.setDriver(driver);
            transportationDriverRepository.save(link);
            driverNames.add(driver.getFullName());
        }

        return mapper.toDto(transportation, driverNames);
    }

    @Transactional(readOnly = true)
    public PageResponse<TransportationDto> getByFilters(TransportationFilter filter) {
        ValidationUtils.validatePeriod(filter.dateFrom(), filter.dateTo(), "Неверный период");
        LocalDateRange range = normalizeRange(filter.dateFrom(), filter.dateTo());

        List<TransportationEntity> entities = filter.clientId() == null
                ? transportationRepository.findAllByDepartureDateGreaterThanEqualAndArrivalDateLessThanEqualOrderByDepartureDateDescIdDesc(
                range.dateFrom(), range.dateTo())
                : transportationRepository.findAllByClientIdAndDepartureDateGreaterThanEqualAndArrivalDateLessThanEqualOrderByDepartureDateDescIdDesc(
                filter.clientId(), range.dateFrom(), range.dateTo());

        Map<Long, List<String>> driversByTransportation = loadDriverNames(entities.stream()
                .map(TransportationEntity::getId)
                .toList());

        List<TransportationDto> rows = entities.stream()
                .filter(t -> filter.driverId() == null || containsDriver(t.getId(), filter.driverId()))
                .map(t -> mapper.toDto(t, driversByTransportation.getOrDefault(t.getId(), List.of())))
                .toList();

        return PageResponseFactory.of(paginationService.toPage(rows, filter.page(), filter.size()));
    }

    @Transactional(readOnly = true)
    public PageResponse<TransportationDto> getDriverHistory(Long driverId, TransportationFilter filter) {
        ValidationUtils.validatePeriod(filter.dateFrom(), filter.dateTo(), "Неверный период");
        LocalDateRange range = normalizeRange(filter.dateFrom(), filter.dateTo());
        var entities = transportationRepository.findByDriverAndPeriod(driverId, range.dateFrom(), range.dateTo());
        var map = loadDriverNames(entities.stream().map(TransportationEntity::getId).toList());
        var rows = entities.stream()
                .map(t -> mapper.toDto(t, map.getOrDefault(t.getId(), List.of())))
                .toList();
        return PageResponseFactory.of(paginationService.toPage(rows, filter.page(), filter.size()));
    }

    private Map<Long, List<String>> loadDriverNames(List<Long> transportationIds) {
        return transportationIds.stream().collect(Collectors.toMap(
                id -> id,
                id -> transportationDriverRepository.findAllByTransportationId(id).stream()
                        .map(link -> link.getDriver().getFullName())
                        .toList()
        ));
    }

    private boolean containsDriver(Long transportationId, Long driverId) {
        return transportationDriverRepository.findAllByTransportationId(transportationId).stream()
                .anyMatch(link -> link.getDriver().getId().equals(driverId));
    }

    private LocalDateRange normalizeRange(java.time.LocalDate from, java.time.LocalDate to) {
        java.time.LocalDate min = from != null ? from : java.time.LocalDate.of(1900, 1, 1);
        java.time.LocalDate max = to != null ? to : java.time.LocalDate.of(2999, 12, 31);
        return new LocalDateRange(min, max);
    }

    private record LocalDateRange(java.time.LocalDate dateFrom, java.time.LocalDate dateTo) {
    }
}
