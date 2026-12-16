package com.techsupply.erp.shared.web;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SearchSpecification {

    private SearchSpecification() {}

    public static <T> Specification<T> textSearch(String search, String... fields) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank() || fields.length == 0) {
                return cb.conjunction();
            }
            String pattern = "%" + search.trim().toLowerCase() + "%";
            List<Predicate> ors = new ArrayList<>();
            for (String field : fields) {
                ors.add(cb.like(cb.lower(root.get(field).as(String.class)), pattern));
            }
            return cb.or(ors.toArray(new Predicate[0]));
        };
    }

    public static <T> Specification<T> equalsUuid(String field, UUID value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.equal(root.get(field), value);
    }

    public static <T> Specification<T> isTrue(String field, Boolean onlyActive) {
        return (root, query, cb) -> Boolean.TRUE.equals(onlyActive) ? cb.isTrue(root.get(field)) : cb.conjunction();
    }
}
