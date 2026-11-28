package com.hetpatel.nexusops.supplier.service;

import com.hetpatel.nexusops.common.api.PageResponse;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryAssignmentRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryAssignmentResponse;

public interface SupplierCategoryAssignmentService {

    SupplierCategoryAssignmentResponse assignCategoryToSupplier(
            CreateSupplierCategoryAssignmentRequest request
    );

    SupplierCategoryAssignmentResponse getSupplierCategoryAssignmentById(
            Long id
    );

    PageResponse<SupplierCategoryAssignmentResponse> getCategoriesBySupplier(
            Long supplierId,
            int page,
            int size
    );

    PageResponse<SupplierCategoryAssignmentResponse> getSuppliersByCategory(
            Long categoryId,
            int page,
            int size
    );

    PageResponse<SupplierCategoryAssignmentResponse> searchSupplierCategoryAssignments(
            Long supplierId,
            Long categoryId,
            String search,
            int page,
            int size
    );

    void removeCategoryFromSupplier(Long supplierId, Long categoryId);

    SupplierCategoryAssignmentResponse restoreSupplierCategoryAssignment(
            Long id
    );
}
