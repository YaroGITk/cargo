package com.example.cargotransport.service;

import com.example.cargotransport.dto.coefficient.ExperienceCoefficientDto;
import com.example.cargotransport.dto.coefficient.ExperienceCoefficientRequest;
import com.example.cargotransport.entity.ExperienceCoefficientEntity;
import com.example.cargotransport.exception.BusinessValidationException;
import com.example.cargotransport.exception.NotFoundException;
import com.example.cargotransport.mapper.ExperienceCoefficientMapper;
import com.example.cargotransport.repository.ExperienceCoefficientRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExperienceCoefficientService {

    private final ExperienceCoefficientRepository repository;
    private final ExperienceCoefficientMapper mapper;

    @Transactional(readOnly = true)
    public List<ExperienceCoefficientDto> getAll() {
        return repository.findAll().stream()
                .sorted((a, b) -> Integer.compare(a.getMinExperience(), b.getMinExperience()))
                .map(mapper::toDto)
                .toList();
    }

    @Transactional
    public ExperienceCoefficientDto create(ExperienceCoefficientRequest request) {
        validateRange(request.minExperience(), request.maxExperience());
        validateConflicts(null, request.minExperience(), request.maxExperience());
        ExperienceCoefficientEntity entity = new ExperienceCoefficientEntity();
        entity.setMinExperience(request.minExperience());
        entity.setMaxExperience(request.maxExperience());
        entity.setCoefficient(request.coefficient());
        return mapper.toDto(repository.save(entity));
    }

    @Transactional
    public ExperienceCoefficientDto update(Long id, ExperienceCoefficientRequest request) {
        validateRange(request.minExperience(), request.maxExperience());
        validateConflicts(id, request.minExperience(), request.maxExperience());
        ExperienceCoefficientEntity entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Коэффициент не найден"));
        entity.setMinExperience(request.minExperience());
        entity.setMaxExperience(request.maxExperience());
        entity.setCoefficient(request.coefficient());
        return mapper.toDto(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Коэффициент не найден");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ExperienceCoefficientEntity getForExperience(int experienceYears) {
        return repository.findApplicable(experienceYears).stream()
                .findFirst()
                .orElseThrow(() -> new BusinessValidationException("Не найден коэффициент для стажа водителя: " + experienceYears));
    }

    private void validateRange(int min, int max) {
        if (max < min) {
            throw new BusinessValidationException("Максимальный стаж не может быть меньше минимального");
        }
    }

    private void validateConflicts(Long id, int min, int max) {
        Long currentId = id == null ? -1L : id;
        if (!repository.findConflicts(currentId, min, max).isEmpty()) {
            throw new BusinessValidationException("Интервалы коэффициентов стажа конфликтуют");
        }
    }
}
