package com.finance.repository;

import com.finance.entity.FinancialRecord;
import com.finance.entity.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository
        extends JpaRepository<FinancialRecord, Long>,
        JpaSpecificationExecutor<FinancialRecord> {



    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);


    Page<FinancialRecord> findByDeletedFalse(Pageable pageable);


    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r " +
            "WHERE r.type = :type AND r.deleted = false")
    BigDecimal sumByType(@Param("type") TransactionType type);


    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r " +
            "WHERE r.type = :type AND r.deleted = false " +
            "AND r.transactionDate BETWEEN :from AND :to")
    BigDecimal sumByTypeAndDateRange(
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);


    @Query("SELECT c.name, COALESCE(SUM(r.amount), 0) " +
            "FROM FinancialRecord r " +
            "LEFT JOIN r.category c " +
            "WHERE r.type = :type AND r.deleted = false " +
            "GROUP BY c.name " +
            "ORDER BY SUM(r.amount) DESC")
    List<Object[]> sumByCategoryAndType(@Param("type") TransactionType type);


    @Query("SELECT YEAR(r.transactionDate), MONTH(r.transactionDate), " +
            "r.type, COALESCE(SUM(r.amount), 0) " +
            "FROM FinancialRecord r " +
            "WHERE r.deleted = false " +
            "AND r.transactionDate BETWEEN :from AND :to " +
            "GROUP BY YEAR(r.transactionDate), MONTH(r.transactionDate), r.type " +
            "ORDER BY YEAR(r.transactionDate), MONTH(r.transactionDate)")
    List<Object[]> monthlyTrends(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);


    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false " +
            "ORDER BY r.transactionDate DESC, r.createdAt DESC")
    List<FinancialRecord> findRecentRecords(Pageable pageable);
}
