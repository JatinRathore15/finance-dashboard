package com.finance.service;

import com.finance.dto.*;
import com.finance.entity.Category;
import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.CategoryRepository;
import com.finance.repository.FinancialRecordRepository;
import com.finance.repository.FinancialRecordSpecification;
import com.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialRecordServiceImpl implements FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;



    @Override
    @Transactional
    public FinancialRecordResponse createRecord(CreateFinancialRecordRequest request,
                                                Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", creatorId));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category", request.getCategoryId()));
        }

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(category)
                .description(request.getDescription())
                .transactionDate(request.getTransactionDate())
                .createdBy(creator)
                .deleted(false)
                .build();

        FinancialRecord saved = recordRepository.save(record);
        log.info("Created financial record id={} type={} amount={}", saved.getId(), saved.getType(), saved.getAmount());
        return toResponse(saved);
    }



    @Override
    @Transactional(readOnly = true)
    public FinancialRecordResponse getRecordById(Long id) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", id));
        return toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FinancialRecordResponse> getRecords(RecordFilterRequest filter) {
        // Cap size at 100 to protect against large page requests
        int size = Math.min(filter.getSize(), 100);

        Sort sort = filter.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(filter.getSortBy()).ascending()
                : Sort.by(filter.getSortBy()).descending();

        PageRequest pageRequest = PageRequest.of(filter.getPage(), size, sort);

        // Build a composed Specification from all provided filter params
        Specification<FinancialRecord> spec = Specification
                .where(FinancialRecordSpecification.notDeleted())
                .and(FinancialRecordSpecification.hasType(filter.getType()))
                .and(FinancialRecordSpecification.hasCategory(filter.getCategoryId()))
                .and(FinancialRecordSpecification.dateFrom(filter.getFrom()))
                .and(FinancialRecordSpecification.dateTo(filter.getTo()))
                .and(FinancialRecordSpecification.descriptionContains(filter.getSearch()));

        Page<FinancialRecord> page = recordRepository.findAll(spec, pageRequest);
        return PageResponse.from(page.map(this::toResponse));
    }



    @Override
    @Transactional
    public FinancialRecordResponse updateRecord(Long id,
                                                UpdateFinancialRecordRequest request,
                                                Long updaterId) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", id));

        User updater = userRepository.findById(updaterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", updaterId));

        // Only apply fields that were explicitly provided
        if (request.getAmount() != null)          record.setAmount(request.getAmount());
        if (request.getType() != null)             record.setType(request.getType());
        if (request.getDescription() != null)      record.setDescription(request.getDescription());
        if (request.getTransactionDate() != null)  record.setTransactionDate(request.getTransactionDate());


        if (request.getCategoryId() != null) {
            if (request.getCategoryId() == 0) {
                record.setCategory(null);
            } else {
                Category category = categoryRepository.findById(request.getCategoryId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Category", request.getCategoryId()));
                record.setCategory(category);
            }
        }

        record.setUpdatedBy(updater);
        FinancialRecord saved = recordRepository.save(record);
        log.info("Updated financial record id={}", id);
        return toResponse(saved);
    }



    @Override
    @Transactional
    public void deleteRecord(Long id) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", id));
        record.setDeleted(true);
        recordRepository.save(record);
        log.info("Soft-deleted financial record id={}", id);
    }



    public FinancialRecordResponse toResponse(FinancialRecord r) {
        return FinancialRecordResponse.builder()
                .id(r.getId())
                .amount(r.getAmount())
                .type(r.getType())
                .categoryId(r.getCategory() != null ? r.getCategory().getId() : null)
                .categoryName(r.getCategory() != null ? r.getCategory().getName() : "Uncategorized")
                .description(r.getDescription())
                .transactionDate(r.getTransactionDate())
                .createdById(r.getCreatedBy().getId())
                .createdByName(r.getCreatedBy().getName())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
