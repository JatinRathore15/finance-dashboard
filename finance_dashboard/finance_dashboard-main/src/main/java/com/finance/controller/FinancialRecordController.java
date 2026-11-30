package com.finance.controller;

import com.finance.dto.*;
import com.finance.service.FinancialRecordService;
import com.finance.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/records")
@RequiredArgsConstructor
@Tag(name = "Financial Records", description = "CRUD operations for financial transactions")
public class FinancialRecordController {

    private final FinancialRecordService recordService;
    private final SecurityUtils securityUtils;

    @GetMapping
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "List records",
            description = "Paginated list with optional filters: type, categoryId, from, to, search")
    public ResponseEntity<ApiResponse<PageResponse<FinancialRecordResponse>>> getRecords(
            @ModelAttribute RecordFilterRequest filter) {

        return ResponseEntity.ok(ApiResponse.success(recordService.getRecords(filter)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "Get a single record by ID")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> getRecordById(
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(recordService.getRecordById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new financial record")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> createRecord(
            @Valid @RequestBody CreateFinancialRecordRequest request) {

        Long currentUserId = securityUtils.getCurrentUserId();
        FinancialRecordResponse created = recordService.createRecord(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Record created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an existing financial record")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFinancialRecordRequest request) {

        Long currentUserId = securityUtils.getCurrentUserId();
        FinancialRecordResponse updated = recordService.updateRecord(id, request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Record updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Soft-delete a financial record",
            description = "Marks the record as deleted; data is preserved in the database")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.ok(ApiResponse.success("Record deleted successfully", null));
    }
}
