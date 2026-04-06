package com.example.cargotransport.dto.common;

import org.springframework.data.domain.Page;

public final class PageResponseFactory {

    private PageResponseFactory() {
    }

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
