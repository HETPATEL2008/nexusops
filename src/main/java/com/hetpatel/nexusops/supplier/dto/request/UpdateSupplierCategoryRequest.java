package com.hetpatel.nexusops.supplier.dto.request;

import com.hetpatel.nexusops.common.validation.ValidationMessages;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class UpdateSupplierCategoryRequest {

    @Pattern(
            regexp = ".*\\S.*",
            message = ValidationMessages.REQUIRED
    )
    @Size(max = 100, message = ValidationMessages.MAX_LENGTH)
    private String name;

    @Pattern(
            regexp = ".*\\S.*",
            message = ValidationMessages.REQUIRED
    )
    @Size(max = 50, message = ValidationMessages.MAX_LENGTH)
    private String code;

    private String description;
}
