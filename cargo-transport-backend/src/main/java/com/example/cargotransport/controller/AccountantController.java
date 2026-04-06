package com.example.cargotransport.controller;

import com.example.cargotransport.dto.coefficient.ExperienceCoefficientDto;
import com.example.cargotransport.dto.coefficient.ExperienceCoefficientRequest;
import com.example.cargotransport.dto.client.ClientDto;
import com.example.cargotransport.dto.common.PageResponse;
import com.example.cargotransport.dto.driver.DriverDto;
import com.example.cargotransport.dto.payment.DriverPaymentCorrectionRequest;
import com.example.cargotransport.dto.payment.DriverPaymentDto;
import com.example.cargotransport.dto.report.ClientRouteReportRow;
import com.example.cargotransport.dto.report.DriverAccrualReportRow;
import com.example.cargotransport.dto.report.ReportFilter;
import com.example.cargotransport.dto.report.TransportationReportRow;
import com.example.cargotransport.dto.transportation.TransportationDto;
import com.example.cargotransport.dto.transportation.TransportationFilter;
import com.example.cargotransport.service.ClientService;
import com.example.cargotransport.service.DriverPaymentService;
import com.example.cargotransport.service.DriverService;
import com.example.cargotransport.service.ExcelExportService;
import com.example.cargotransport.service.ExperienceCoefficientService;
import com.example.cargotransport.service.ReportService;
import com.example.cargotransport.service.TransportationService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/accountant")
@RequiredArgsConstructor
public class AccountantController {

    private final TransportationService transportationService;
    private final DriverPaymentService paymentService;
    private final ExperienceCoefficientService coefficientService;
    private final ClientService clientService;
    private final DriverService driverService;
    private final ReportService reportService;
    private final ExcelExportService excelExportService;

    @GetMapping("/clients")
    public List<ClientDto> clients() {
        return clientService.getAll(false);
    }

    @GetMapping("/drivers")
    public List<DriverDto> drivers() {
        return driverService.getAll();
    }

    @GetMapping("/transportations")
    public PageResponse<TransportationDto> transportations(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long driverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return transportationService.getByFilters(new TransportationFilter(dateFrom, dateTo, clientId, driverId, page, size));
    }

    @PostMapping("/payments/calculate")
    public void calculatePayments() {
        paymentService.calculateUnprocessedPayments();
    }

    @GetMapping("/payments")
    public PageResponse<DriverPaymentDto> payments(
            @RequestParam(required = false) Long driverId,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return paymentService.getByFilters(driverId, clientId, dateFrom, dateTo, page, size);
    }

    @PutMapping("/payments/{paymentId}/correction")
    public DriverPaymentDto correctPayment(@PathVariable Long paymentId, @Valid @RequestBody DriverPaymentCorrectionRequest request) {
        return paymentService.correct(paymentId, request);
    }

    @GetMapping("/coefficients")
    public List<ExperienceCoefficientDto> coefficients() {
        return coefficientService.getAll();
    }

    @PostMapping("/coefficients")
    public ExperienceCoefficientDto createCoefficient(@Valid @RequestBody ExperienceCoefficientRequest request) {
        return coefficientService.create(request);
    }

    @PutMapping("/coefficients/{id}")
    public ExperienceCoefficientDto updateCoefficient(@PathVariable Long id, @Valid @RequestBody ExperienceCoefficientRequest request) {
        return coefficientService.update(id, request);
    }

    @DeleteMapping("/coefficients/{id}")
    public void deleteCoefficient(@PathVariable Long id) {
        coefficientService.delete(id);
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

    @GetMapping("/reports/transportations")
    public List<TransportationReportRow> transportationReport(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long driverId) {
        return reportService.transportationsReport(new ReportFilter(dateFrom, dateTo, clientId, driverId));
    }

    @GetMapping("/reports/routes")
    public List<ClientRouteReportRow> routesReport(@RequestParam(required = false) Long clientId) {
        return reportService.clientRoutesReport(new ReportFilter(null, null, clientId, null));
    }

    @GetMapping("/reports/accruals")
    public List<DriverAccrualReportRow> accrualsReport(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long driverId) {
        return reportService.driverAccrualReport(new ReportFilter(dateFrom, dateTo, clientId, driverId));
    }

    @GetMapping("/reports/transportations/excel")
    public ResponseEntity<byte[]> transportationsExcel(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long driverId) {
        var data = reportService.transportationsReport(new ReportFilter(dateFrom, dateTo, clientId, driverId));
        return excel("transportations.xlsx", excelExportService.transportationReport(data));
    }

    @GetMapping("/reports/routes/excel")
    public ResponseEntity<byte[]> routesExcel(@RequestParam(required = false) Long clientId) {
        var data = reportService.clientRoutesReport(new ReportFilter(null, null, clientId, null));
        return excel("routes.xlsx", excelExportService.routesReport(data));
    }

    @GetMapping("/reports/accruals/excel")
    public ResponseEntity<byte[]> accrualsExcel(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long driverId) {
        var data = reportService.driverAccrualReport(new ReportFilter(dateFrom, dateTo, clientId, driverId));
        return excel("accruals.xlsx", excelExportService.accrualReport(data));
    }

    private ResponseEntity<byte[]> excel(String filename, byte[] body) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(body);
    }
}
