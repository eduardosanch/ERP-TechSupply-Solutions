package com.techsupply.erp.shared.web;

import com.techsupply.erp.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageResponseTest {

    @Test
    void rechazaSizeMayorAlMaximoPermitido() {
        assertThatThrownBy(() -> PageResponse.toPageable(0, 101, Sort.unsorted()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void construyePageableValido() {
        var pageable = PageResponse.toPageable(1, 20, Sort.by("nombre"));
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(20);
    }
}
