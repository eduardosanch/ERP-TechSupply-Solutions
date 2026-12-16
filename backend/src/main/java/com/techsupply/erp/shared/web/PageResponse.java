package com.techsupply.erp.shared.web;

import com.techsupply.erp.shared.exception.BusinessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static final int MAX_PAGE_SIZE = 100;

    public static <T> PageResponse<T> of(Page<T> springPage) {
        return new PageResponse<>(
                springPage.getContent(),
                springPage.getNumber(),
                springPage.getSize(),
                springPage.getTotalElements(),
                springPage.getTotalPages()
        );
    }

    public static Pageable toPageable(int page, int size, Sort sort) {
        if (page < 0) {
            throw new BusinessException("El parámetro page debe ser >= 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessException("El parámetro size debe estar entre 1 y " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(page, size, sort);
    }
}
