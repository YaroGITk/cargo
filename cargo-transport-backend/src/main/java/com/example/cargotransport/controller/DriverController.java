package com.example.cargotransport.controller;

import com.example.cargotransport.dto.common.PageResponse;
import com.example.cargotransport.dto.payment.DriverPaymentDto;
import com.example.cargotransport.dto.transportation.TransportationDto;
import com.example.cargotransport.dto.transportation.TransportationFilter;
import com.example.cargotransport.security.SecurityUtils;
import com.example.cargotransport.service.DriverPaymentService;
import com.example.cargotransport.service.TransportationService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/driver")
@RequiredArgsConstructor
public class DriverController {

    private final TransportationService transportationService;
    private final DriverPaymentService paymentService;

    @GetMapping("/transportations")
    public PageResponse<TransportationDto> myTransportations(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long driverId = SecurityUtils.requireCurrentDriverId();
        return transportationService.getDriverHistory(driverId, new TransportationFilter(dateFrom, dateTo, null, null, page, size));
    }

    @GetMapping("/payments")
    public PageResponse<DriverPaymentDto> myPayments(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long driverId = SecurityUtils.requireCurrentDriverId();
        return paymentService.getByFilters(driverId, null, dateFrom, dateTo, page, size);
    }
}
