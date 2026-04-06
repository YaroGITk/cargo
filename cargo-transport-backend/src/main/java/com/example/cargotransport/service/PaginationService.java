package com.example.cargotransport.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class PaginationService {

    public <T> Page<T> toPage(List<T> source, int page, int size) {
        int normalizedSize = Math.max(1, size);
        int normalizedPage = Math.max(0, page);
        int from = normalizedPage * normalizedSize;
        if (from >= source.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(normalizedPage, normalizedSize), source.size());
        }
        int to = Math.min(source.size(), from + normalizedSize);
        return new PageImpl<>(source.subList(from, to), PageRequest.of(normalizedPage, normalizedSize), source.size());
    }
}
