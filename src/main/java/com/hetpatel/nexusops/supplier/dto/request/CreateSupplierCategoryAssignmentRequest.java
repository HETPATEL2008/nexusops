package com.hetpatel.nexusops.supplier.dto.request;

import com.hetpatel.nexusops.common.validation.ValidationMessages;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Data;

@Data
public class CreateSupplierCategoryAssignmentRequest {

    @NotNull(message = ValidationMessages.REQUIRED)
    @Positive(message = ValidationMessages.POSITIVE)
    private Long supplierId;

    @NotNull(message = ValidationMessages.REQUIRED)
    @Positive(message = ValidationMessages.POSITIVE)
    private Long categoryId;
}
