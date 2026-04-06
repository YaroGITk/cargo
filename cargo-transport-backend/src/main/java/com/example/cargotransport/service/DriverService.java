package com.example.cargotransport.service;

import com.example.cargotransport.dto.driver.DriverDto;
import com.example.cargotransport.dto.driver.DriverRequest;
import com.example.cargotransport.exception.NotFoundException;
import com.example.cargotransport.mapper.DriverMapper;
import com.example.cargotransport.repository.DriverRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverMapper mapper;

    @Transactional(readOnly = true)
    public List<DriverDto> getAll() {
        return driverRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Transactional
    public DriverDto create(DriverRequest request) {
        var driver = new com.example.cargotransport.entity.DriverEntity();
        driver.setFullName(request.fullName());
        driver.setExperienceYears(request.experienceYears());
        driver.setActive(request.active());
        return mapper.toDto(driverRepository.save(driver));
    }

    @Transactional
    public DriverDto update(Long id, DriverRequest request) {
        var driver = driverRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Водитель не найден"));
        driver.setFullName(request.fullName());
        driver.setExperienceYears(request.experienceYears());
        driver.setActive(request.active());
        return mapper.toDto(driverRepository.save(driver));
    }
}
