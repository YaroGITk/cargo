package com.example.cargotransport.validation;

import com.example.cargotransport.exception.BusinessValidationException;
import java.time.LocalDate;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void validatePeriod(LocalDate from, LocalDate to, String error) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new BusinessValidationException(error);
        }
    }
}
