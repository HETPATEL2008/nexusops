package com.hetpatel.nexusops.supplier.dto.response;

import java.time.Instant;

import lombok.Data;

@Data
public class SupplierCategoryAssignmentResponse {

    private Long id;
    private Long supplierId;
    private Long categoryId;
    private Instant createdAt;
    private Long createdBy;
    private Instant updatedAt;
    private Long lastUpdatedBy;
}
