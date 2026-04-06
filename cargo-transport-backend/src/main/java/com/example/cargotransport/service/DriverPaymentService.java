package com.example.cargotransport.service;

import com.example.cargotransport.dto.common.PageResponse;
import com.example.cargotransport.dto.common.PageResponseFactory;
import com.example.cargotransport.dto.payment.DriverPaymentCorrectionRequest;
import com.example.cargotransport.dto.payment.DriverPaymentDto;
import com.example.cargotransport.entity.DriverPaymentEntity;
import com.example.cargotransport.entity.TransportationDriverEntity;
import com.example.cargotransport.entity.TransportationEntity;
import com.example.cargotransport.exception.BusinessValidationException;
import com.example.cargotransport.exception.NotFoundException;
import com.example.cargotransport.mapper.DriverPaymentMapper;
import com.example.cargotransport.repository.DriverPaymentRepository;
import com.example.cargotransport.repository.TransportationDriverRepository;
import com.example.cargotransport.repository.TransportationRepository;
import com.example.cargotransport.validation.ValidationUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DriverPaymentService {

    private final DriverPaymentRepository paymentRepository;
    private final TransportationRepository transportationRepository;
    private final TransportationDriverRepository transportationDriverRepository;
    private final ExperienceCoefficientService coefficientService;
    private final DriverPaymentMapper mapper;
    private final PaginationService paginationService;

    @Transactional
    public void calculateUnprocessedPayments() {
        var transportations = transportationRepository.findAllByOrderByDepartureDateDescIdDesc();
        if (transportations.isEmpty()) {
            return;
        }

        var transportationIds = transportations.stream()
                .map(TransportationEntity::getId)
                .toList();

        Map<Long, List<TransportationDriverEntity>> driversByTransportation = transportationDriverRepository
                .findAllByTransportationIdIn(transportationIds)
                .stream()
                .collect(Collectors.groupingBy(link -> link.getTransportation().getId()));

        Map<Long, Set<Long>> paidDriverIdsByTransportation = paymentRepository
                .findAllByTransportationIdIn(transportationIds)
                .stream()
                .collect(Collectors.groupingBy(
                        payment -> payment.getTransportation().getId(),
                        Collectors.mapping(payment -> payment.getDriver().getId(), Collectors.toSet())
                ));

        var newPayments = transportations.stream()
                .flatMap(transportation -> driversByTransportation
                        .getOrDefault(transportation.getId(), List.of())
                        .stream()
                        .filter(link -> !paidDriverIdsByTransportation
                                .getOrDefault(transportation.getId(), Set.of())
                                .contains(link.getDriver().getId()))
                        .map(link -> buildPayment(transportation, link)))
                .toList();

        if (!newPayments.isEmpty()) {
            paymentRepository.saveAll(newPayments);
        }
    }

    private DriverPaymentEntity buildPayment(TransportationEntity transportation, TransportationDriverEntity link) {
        var coefficient = coefficientService.getForExperience(link.getDriver().getExperienceYears());
        BigDecimal autoCalculatedAmount = transportation.getRoute().getBasePayment()
                .multiply(coefficient.getCoefficient())
                .add(transportation.getPremium())
                .setScale(2, RoundingMode.HALF_UP);

        var payment = new DriverPaymentEntity();
        payment.setTransportation(transportation);
        payment.setDriver(link.getDriver());
        payment.setBasePayment(transportation.getRoute().getBasePayment());
        payment.setExperienceCoefficient(coefficient.getCoefficient());
        payment.setPremium(transportation.getPremium());
        payment.setAutoCalculatedAmount(autoCalculatedAmount);
        payment.setFinalAmount(autoCalculatedAmount);
        payment.setManualCorrection(false);
        payment.setCalculatedAt(OffsetDateTime.now());
        payment.setUpdatedAt(OffsetDateTime.now());
        return payment;
    }

    @Transactional(readOnly = true)
    public PageResponse<DriverPaymentDto> getByFilters(Long driverId, Long clientId, LocalDate from, LocalDate to, int page, int size) {
        ValidationUtils.validatePeriod(from, to, "Неверный период");
        LocalDate normalizedFrom = from != null ? from : LocalDate.of(1900, 1, 1);
        LocalDate normalizedTo = to != null ? to : LocalDate.of(2999, 12, 31);
        var rows = paymentRepository
                .findAllByTransportationDepartureDateGreaterThanEqualAndTransportationArrivalDateLessThanEqualOrderByTransportationDepartureDateDescIdDesc(
                        normalizedFrom, normalizedTo)
                .stream()
                .filter(payment -> driverId == null || payment.getDriver().getId().equals(driverId))
                .filter(payment -> clientId == null || payment.getTransportation().getClient().getId().equals(clientId))
                .map(mapper::toDto)
                .toList();
        return PageResponseFactory.of(paginationService.toPage(rows, page, size));
    }

    @Transactional
    public DriverPaymentDto correct(Long paymentId, DriverPaymentCorrectionRequest request) {
        var payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Начисление не найдено"));

        BigDecimal premium = request.premium() != null ? request.premium() : payment.getPremium();
        BigDecimal finalAmount = request.finalAmount() != null ? request.finalAmount() : payment.getFinalAmount();
        if (premium.compareTo(BigDecimal.ZERO) < 0 || finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessValidationException("Премия и итоговая сумма не могут быть отрицательными");
        }
        payment.setPremium(premium);
        payment.setManualCorrectedAmount(finalAmount);
        payment.setFinalAmount(finalAmount);
        payment.setManualCorrection(true);
        payment.setUpdatedAt(OffsetDateTime.now());
        return mapper.toDto(paymentRepository.save(payment));
    }
}
