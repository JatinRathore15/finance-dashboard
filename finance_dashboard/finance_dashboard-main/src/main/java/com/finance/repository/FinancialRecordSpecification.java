package com.finance.repository;

import com.finance.entity.FinancialRecord;
import com.finance.entity.enums.TransactionType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class FinancialRecordSpecification {

    private FinancialRecordSpecification() { }


    public static Specification<FinancialRecord> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }


    public static Specification<FinancialRecord> hasType(TransactionType type) {
        return (root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type);
    }


    public static Specification<FinancialRecord> hasCategory(Long categoryId) {
        return (root, query, cb) ->
                categoryId == null ? null
                        : cb.equal(root.get("category").get("id"), categoryId);
    }


    public static Specification<FinancialRecord> dateFrom(LocalDate startDate) {
        return (root, query, cb) ->
                startDate == null ? null
                        : cb.greaterThanOrEqualTo(root.get("transactionDate"), startDate);
    }


    public static Specification<FinancialRecord> dateTo(LocalDate endDate) {
        return (root, query, cb) ->
                endDate == null ? null
                        : cb.lessThanOrEqualTo(root.get("transactionDate"), endDate);
    }


    public static Specification<FinancialRecord> descriptionContains(String keyword) {
        return (root, query, cb) ->
                keyword == null || keyword.isBlank() ? null
                        : cb.like(cb.lower(root.get("description")),
                        "%" + keyword.toLowerCase() + "%");
    }
}
