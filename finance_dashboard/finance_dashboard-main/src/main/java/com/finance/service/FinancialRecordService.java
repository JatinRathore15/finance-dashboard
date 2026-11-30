package com.finance.service;

import com.finance.dto.*;

public interface FinancialRecordService {

    FinancialRecordResponse createRecord(CreateFinancialRecordRequest request, Long creatorId);

    FinancialRecordResponse getRecordById(Long id);

    PageResponse<FinancialRecordResponse> getRecords(RecordFilterRequest filter);

    FinancialRecordResponse updateRecord(Long id, UpdateFinancialRecordRequest request, Long updaterId);

    void deleteRecord(Long id);  // soft delete
}
