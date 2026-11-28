package com.hetpatel.nexusops.supplier.mapper;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryAssignmentRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryAssignmentResponse;

import com.hetpatel.nexusops.supplier.entity.SupplierCategoryAssignment;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SupplierCategoryAssignmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "supplier", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastUpdatedBy", ignore = true)
    SupplierCategoryAssignment toEntity(
            CreateSupplierCategoryAssignmentRequest createSupplierCategoryAssignmentRequest
    );

    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "categoryId", source = "category.id")
    SupplierCategoryAssignmentResponse toResponse(
            SupplierCategoryAssignment supplierCategoryAssignment
    );
}
