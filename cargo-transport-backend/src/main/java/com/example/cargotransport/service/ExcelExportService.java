package com.example.cargotransport.service;

import com.example.cargotransport.dto.report.ClientRouteReportRow;
import com.example.cargotransport.dto.report.DriverAccrualReportRow;
import com.example.cargotransport.dto.report.TransportationReportRow;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ExcelExportService {

    public byte[] transportationReport(List<TransportationReportRow> rows) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = wb.createSheet("Перевозки");
            createRow(sheet.createRow(0), "№ перевозки", "Клиент", "Маршрут", "Водители", "Дата отправки", "Дата прибытия", "Премия");
            int idx = 1;
            for (var row : rows) {
                createRow(sheet.createRow(idx++),
                        String.valueOf(row.transportationId()),
                        row.client(),
                        row.route(),
                        row.drivers(),
                        String.valueOf(row.departureDate()),
                        String.valueOf(row.arrivalDate()),
                        row.premium().toString());
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка формирования Excel", e);
        }
    }

    public byte[] routesReport(List<ClientRouteReportRow> rows) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = wb.createSheet("Маршруты");
            createRow(sheet.createRow(0), "№ маршрута", "Клиент", "Маршрут", "Расстояние", "Базовая оплата", "Статус");
            int idx = 1;
            for (var row : rows) {
                createRow(sheet.createRow(idx++),
                        String.valueOf(row.routeId()),
                        row.client(),
                        row.route(),
                        row.distance().toString(),
                        row.basePayment().toString(),
                        row.status());
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка формирования Excel", e);
        }
    }

    public byte[] accrualReport(List<DriverAccrualReportRow> rows) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = wb.createSheet("Начисления");
            createRow(sheet.createRow(0), "№ начисления", "Водитель", "Клиент", "Маршрут", "Дата отправки", "Базовая оплата", "Коэфф. стажа", "Премия", "Авторасчёт", "Итог", "Ручная корректировка");
            int idx = 1;
            for (var row : rows) {
                createRow(sheet.createRow(idx++),
                        String.valueOf(row.paymentId()),
                        row.driver(),
                        row.client(),
                        row.route(),
                        String.valueOf(row.departureDate()),
                        row.basePayment().toString(),
                        row.coefficient().toString(),
                        row.premium().toString(),
                        row.autoAmount().toString(),
                        row.finalAmount().toString(),
                        row.manualCorrection() ? "Да" : "Нет");
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка формирования Excel", e);
        }
    }

    private void createRow(Row row, String... values) {
        for (int i = 0; i < values.length; i++) {
            row.createCell(i).setCellValue(values[i]);
        }
    }
}
