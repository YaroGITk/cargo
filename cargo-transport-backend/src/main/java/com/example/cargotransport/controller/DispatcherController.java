package com.example.cargotransport.controller;

import com.example.cargotransport.dto.client.ClientDto;
import com.example.cargotransport.dto.client.ClientRequest;
import com.example.cargotransport.dto.common.PageResponse;
import com.example.cargotransport.dto.driver.DriverDto;
import com.example.cargotransport.dto.driver.DriverRequest;
import com.example.cargotransport.dto.route.ClientRouteDto;
import com.example.cargotransport.dto.route.ClientRouteRequest;
import com.example.cargotransport.dto.transportation.TransportationCreateRequest;
import com.example.cargotransport.dto.transportation.TransportationDto;
import com.example.cargotransport.dto.transportation.TransportationFilter;
import com.example.cargotransport.service.ClientRouteService;
import com.example.cargotransport.service.ClientService;
import com.example.cargotransport.service.DriverService;
import com.example.cargotransport.service.TransportationService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dispatcher")
@RequiredArgsConstructor
public class DispatcherController {

    private final ClientService clientService;
    private final ClientRouteService routeService;
    private final DriverService driverService;
    private final TransportationService transportationService;

    @GetMapping("/clients")
    public List<ClientDto> clients(@RequestParam(defaultValue = "false") boolean includeDeleted) {
        return clientService.getAll(includeDeleted);
    }

    @PostMapping("/clients")
    public ClientDto createClient(@Valid @RequestBody ClientRequest request) {
        return clientService.create(request);
    }

    @PutMapping("/clients/{id}")
    public ClientDto updateClient(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request);
    }

    @DeleteMapping("/clients/{id}")
    public void deleteClient(@PathVariable Long id) {
        clientService.softDelete(id);
    }

    @PostMapping("/clients/{id}/archive")
    public void archiveClient(@PathVariable Long id) {
        clientService.archive(id);
    }

    @PostMapping("/clients/{id}/restore")
    public void restoreClient(@PathVariable Long id) {
        clientService.restore(id);
    }

    @GetMapping("/routes")
    public List<ClientRouteDto> routes(@RequestParam Long clientId, @RequestParam(defaultValue = "false") boolean onlyActive) {
        return routeService.getByClient(clientId, onlyActive);
    }

    @PostMapping("/routes")
    public ClientRouteDto createRoute(@Valid @RequestBody ClientRouteRequest request) {
        return routeService.create(request);
    }

    @PutMapping("/routes/{id}")
    public ClientRouteDto updateRoute(@PathVariable Long id, @Valid @RequestBody ClientRouteRequest request) {
        return routeService.update(id, request);
    }

    @PostMapping("/routes/{id}/archive")
    public ClientRouteDto archiveRoute(@PathVariable Long id) {
        return routeService.archive(id);
    }

    @GetMapping("/drivers")
    public List<DriverDto> drivers() {
        return driverService.getAll();
    }

    @PostMapping("/drivers")
    public DriverDto createDriver(@Valid @RequestBody DriverRequest request) {
        return driverService.create(request);
    }

    @PutMapping("/drivers/{id}")
    public DriverDto updateDriver(@PathVariable Long id, @Valid @RequestBody DriverRequest request) {
        return driverService.update(id, request);
    }

    @PostMapping("/transportations")
    public TransportationDto createTransportation(@Valid @RequestBody TransportationCreateRequest request) {
        return transportationService.create(request);
    }

    @GetMapping("/transportations")
    public PageResponse<TransportationDto> transportations(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Long clientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return transportationService.getByFilters(new TransportationFilter(dateFrom, dateTo, clientId, null, page, size));
    }

    @GetMapping("/drivers/{driverId}/history")
    public PageResponse<TransportationDto> driverHistory(
            @PathVariable Long driverId,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return transportationService.getDriverHistory(driverId, new TransportationFilter(dateFrom, dateTo, null, null, page, size));
    }
}
