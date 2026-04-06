package com.example.cargotransport.service;

import com.example.cargotransport.dto.report.ClientRouteReportRow;
import com.example.cargotransport.dto.report.DriverAccrualReportRow;
import com.example.cargotransport.dto.report.ReportFilter;
import com.example.cargotransport.dto.report.TransportationReportRow;
import com.example.cargotransport.repository.ClientRouteRepository;
import com.example.cargotransport.repository.DriverPaymentRepository;
import com.example.cargotransport.repository.TransportationDriverRepository;
import com.example.cargotransport.repository.TransportationRepository;
import com.example.cargotransport.validation.ValidationUtils;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransportationRepository transportationRepository;
    private final TransportationDriverRepository transportationDriverRepository;
    private final ClientRouteRepository clientRouteRepository;
    private final DriverPaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public List<TransportationReportRow> transportationsReport(ReportFilter filter) {
        ValidationUtils.validatePeriod(filter.dateFrom(), filter.dateTo(), "Неверный период");
        LocalDate from = filter.dateFrom() != null ? filter.dateFrom() : LocalDate.of(1900, 1, 1);
        LocalDate to = filter.dateTo() != null ? filter.dateTo() : LocalDate.of(2999, 12, 31);
        List<com.example.cargotransport.entity.TransportationEntity> transportations = filter.clientId() == null
                ? transportationRepository.findAllByDepartureDateGreaterThanEqualAndArrivalDateLessThanEqualOrderByDepartureDateDescIdDesc(from, to)
                : transportationRepository.findAllByClientIdAndDepartureDateGreaterThanEqualAndArrivalDateLessThanEqualOrderByDepartureDateDescIdDesc(filter.clientId(), from, to);
        return transportations.stream()
                .filter(t -> filter.driverId() == null || transportationDriverRepository.findAllByTransportationId(t.getId())
                        .stream().anyMatch(link -> link.getDriver().getId().equals(filter.driverId())))
                .map(t -> new TransportationReportRow(
                        t.getId(),
                        t.getClient().getName(),
                        t.getRoute().getRouteName(),
                        transportationDriverRepository.findAllByTransportationId(t.getId()).stream()
                                .map(link -> link.getDriver().getFullName())
                                .collect(Collectors.joining(", ")),
                        t.getDepartureDate(),
                        t.getArrivalDate(),
                        t.getPremium()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ClientRouteReportRow> clientRoutesReport(ReportFilter filter) {
        if (filter.clientId() == null) {
            return clientRouteRepository.findAll().stream()
                    .map(r -> new ClientRouteReportRow(
                            r.getId(),
                            r.getClient().getName(),
                            r.getRouteName(),
                            r.getDistance(),
                            r.getBasePayment(),
                            r.getStatus().name()))
                    .toList();
        }
        return clientRouteRepository.findAllByClientIdOrderByRouteNameAsc(filter.clientId()).stream()
                .map(r -> new ClientRouteReportRow(
                        r.getId(),
                        r.getClient().getName(),
                        r.getRouteName(),
                        r.getDistance(),
                        r.getBasePayment(),
                        r.getStatus().name()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DriverAccrualReportRow> driverAccrualReport(ReportFilter filter) {
        ValidationUtils.validatePeriod(filter.dateFrom(), filter.dateTo(), "Неверный период");
        LocalDate from = filter.dateFrom() != null ? filter.dateFrom() : LocalDate.of(1900, 1, 1);
        LocalDate to = filter.dateTo() != null ? filter.dateTo() : LocalDate.of(2999, 12, 31);
        return paymentRepository
                .findAllByTransportationDepartureDateGreaterThanEqualAndTransportationArrivalDateLessThanEqualOrderByTransportationDepartureDateDescIdDesc(from, to)
                .stream()
                .filter(p -> filter.driverId() == null || p.getDriver().getId().equals(filter.driverId()))
                .filter(p -> filter.clientId() == null || p.getTransportation().getClient().getId().equals(filter.clientId()))
                .map(p -> new DriverAccrualReportRow(
                        p.getId(),
                        p.getDriver().getFullName(),
                        p.getTransportation().getClient().getName(),
                        p.getTransportation().getRoute().getRouteName(),
                        p.getTransportation().getDepartureDate(),
                        p.getBasePayment(),
                        p.getExperienceCoefficient(),
                        p.getPremium(),
                        p.getAutoCalculatedAmount(),
                        p.getFinalAmount(),
                        p.isManualCorrection()
                ))
                .toList();
    }
}
