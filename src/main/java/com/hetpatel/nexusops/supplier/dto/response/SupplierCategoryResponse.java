package com.hetpatel.nexusops.supplier.dto.response;

import java.time.Instant;

import lombok.Data;

@Data
public class SupplierCategoryResponse {

    private Long id;
    private String name;
    private String code;
    private String description;
    private Boolean isActive;
    private Instant createdAt;
    private Long createdBy;
    private Instant updatedAt;
    private Long lastUpdatedBy;
}
