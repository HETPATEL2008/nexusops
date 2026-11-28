package com.hetpatel.nexusops.supplier.service;

import com.hetpatel.nexusops.common.api.PageResponse;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryRequest;
import com.hetpatel.nexusops.supplier.dto.request.UpdateSupplierCategoryRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryResponse;

public interface SupplierCategoryService {

    SupplierCategoryResponse createSupplierCategory(
            CreateSupplierCategoryRequest request
    );

    SupplierCategoryResponse getSupplierCategoryById(Long id);

    SupplierCategoryResponse getSupplierCategoryByCode(String code);

    PageResponse<SupplierCategoryResponse> getAllSupplierCategories(
            int page,
            int size
    );

    PageResponse<SupplierCategoryResponse> getActiveSupplierCategories(
            int page,
            int size
    );

    PageResponse<SupplierCategoryResponse> searchSupplierCategories(
            Boolean isActive,
            String search,
            int page,
            int size
    );

    SupplierCategoryResponse updateSupplierCategory(
            Long id,
            UpdateSupplierCategoryRequest request
    );

    SupplierCategoryResponse activateSupplierCategory(Long id);

    SupplierCategoryResponse deactivateSupplierCategory(Long id);

    void deleteSupplierCategory(Long id);

    SupplierCategoryResponse restoreSupplierCategory(Long id);
}
