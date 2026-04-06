package com.example.cargotransport.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cargotransport.entity.ClientRouteEntity;
import com.example.cargotransport.entity.DriverEntity;
import com.example.cargotransport.entity.DriverPaymentEntity;
import com.example.cargotransport.entity.ExperienceCoefficientEntity;
import com.example.cargotransport.entity.TransportationDriverEntity;
import com.example.cargotransport.entity.TransportationEntity;
import com.example.cargotransport.mapper.DriverPaymentMapper;
import com.example.cargotransport.mapper.ExperienceCoefficientMapper;
import com.example.cargotransport.repository.DriverPaymentRepository;
import com.example.cargotransport.repository.ExperienceCoefficientRepository;
import com.example.cargotransport.repository.TransportationDriverRepository;
import com.example.cargotransport.repository.TransportationRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DriverPaymentServiceTest {

    @Mock
    private DriverPaymentRepository paymentRepository;
    @Mock
    private TransportationRepository transportationRepository;
    @Mock
    private TransportationDriverRepository transportationDriverRepository;
    @Mock
    private ExperienceCoefficientRepository experienceCoefficientRepository;

    private DriverPaymentService service;

    @BeforeEach
    void setUp() {
        ExperienceCoefficientService coefficientService = new ExperienceCoefficientService(
                experienceCoefficientRepository,
                new ExperienceCoefficientMapper()
        );
        service = new DriverPaymentService(
                paymentRepository,
                transportationRepository,
                transportationDriverRepository,
                coefficientService,
                new DriverPaymentMapper(),
                new PaginationService()
        );
    }

    @Test
    void calculateUnprocessedPayments_shouldSaveOnlyMissingDriverPayments() {
        TransportationEntity transportation = transportation(10L, "1000.00", "100.00");
        DriverEntity driver1 = driver(1L, 5);
        DriverEntity driver2 = driver(2L, 10);

        TransportationDriverEntity link1 = link(transportation, driver1);
        TransportationDriverEntity link2 = link(transportation, driver2);

        DriverPaymentEntity existingPayment = new DriverPaymentEntity();
        existingPayment.setTransportation(transportation);
        existingPayment.setDriver(driver1);

        ExperienceCoefficientEntity coefficient = new ExperienceCoefficientEntity();
        coefficient.setCoefficient(new BigDecimal("1.20"));

        when(transportationRepository.findAllByOrderByDepartureDateDescIdDesc())
                .thenReturn(List.of(transportation));
        when(transportationDriverRepository.findAllByTransportationIdIn(List.of(10L)))
                .thenReturn(List.of(link1, link2));
        when(paymentRepository.findAllByTransportationIdIn(List.of(10L)))
                .thenReturn(List.of(existingPayment));
        when(experienceCoefficientRepository.findApplicable(10)).thenReturn(List.of(coefficient));

        service.calculateUnprocessedPayments();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<DriverPaymentEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(paymentRepository).saveAll(captor.capture());
        List<DriverPaymentEntity> saved = captor.getValue();

        assertThat(saved).hasSize(1);
        DriverPaymentEntity newPayment = saved.getFirst();
        assertThat(newPayment.getDriver().getId()).isEqualTo(2L);
        assertThat(newPayment.getBasePayment()).isEqualByComparingTo("1000.00");
        assertThat(newPayment.getPremium()).isEqualByComparingTo("100.00");
        assertThat(newPayment.getExperienceCoefficient()).isEqualByComparingTo("1.20");
        assertThat(newPayment.getAutoCalculatedAmount()).isEqualByComparingTo("1300.00");
        assertThat(newPayment.getFinalAmount()).isEqualByComparingTo("1300.00");
        assertThat(newPayment.isManualCorrection()).isFalse();
    }

    @Test
    void calculateUnprocessedPayments_shouldNotSaveWhenNoTransportations() {
        when(transportationRepository.findAllByOrderByDepartureDateDescIdDesc()).thenReturn(List.of());

        service.calculateUnprocessedPayments();

        verify(transportationDriverRepository, never()).findAllByTransportationIdIn(anyList());
        verify(paymentRepository, never()).saveAll(anyList());
    }

    private TransportationEntity transportation(Long id, String basePayment, String premium) {
        ClientRouteEntity route = new ClientRouteEntity();
        route.setBasePayment(new BigDecimal(basePayment));

        TransportationEntity transportation = new TransportationEntity();
        transportation.setId(id);
        transportation.setRoute(route);
        transportation.setPremium(new BigDecimal(premium));
        return transportation;
    }

    private DriverEntity driver(Long id, int experience) {
        DriverEntity driver = new DriverEntity();
        driver.setId(id);
        driver.setExperienceYears(experience);
        return driver;
    }

    private TransportationDriverEntity link(TransportationEntity transportation, DriverEntity driver) {
        TransportationDriverEntity link = new TransportationDriverEntity();
        link.setTransportation(transportation);
        link.setDriver(driver);
        return link;
    }
}
