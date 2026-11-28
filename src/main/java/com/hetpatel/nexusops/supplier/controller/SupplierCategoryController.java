package com.hetpatel.nexusops.supplier.controller;

import com.hetpatel.nexusops.common.api.ApiResponse;
import com.hetpatel.nexusops.common.api.ApiStatus;
import com.hetpatel.nexusops.common.api.PageResponse;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryRequest;
import com.hetpatel.nexusops.supplier.dto.request.UpdateSupplierCategoryRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryResponse;

import com.hetpatel.nexusops.supplier.service.SupplierCategoryService;

import jakarta.validation.Valid;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/supplier-categories")
@Validated
@RequiredArgsConstructor
public class SupplierCategoryController {

    private final SupplierCategoryService supplierCategoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> createSupplierCategory(
            @Valid @RequestBody CreateSupplierCategoryRequest request) {

        SupplierCategoryResponse response = supplierCategoryService.createSupplierCategory(request);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.CREATED,
                        "Supplier category created successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> getSupplierCategoryById(
            @PathVariable @Positive Long id) {

        SupplierCategoryResponse response = supplierCategoryService.getSupplierCategoryById(id);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> getSupplierCategoryByCode(
            @PathVariable String code) {

        SupplierCategoryResponse response = supplierCategoryService.getSupplierCategoryByCode(code);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SupplierCategoryResponse>>> getAllSupplierCategories(
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size) {

        PageResponse<SupplierCategoryResponse> response =
                supplierCategoryService.getAllSupplierCategories(page, size);

        ApiResponse<PageResponse<SupplierCategoryResponse>> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier categories retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<PageResponse<SupplierCategoryResponse>>> getActiveSupplierCategories(
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size) {

        PageResponse<SupplierCategoryResponse> response =
                supplierCategoryService.getActiveSupplierCategories(page, size);

        ApiResponse<PageResponse<SupplierCategoryResponse>> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Active supplier categories retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<SupplierCategoryResponse>>> searchSupplierCategories(
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size) {

        PageResponse<SupplierCategoryResponse> response =
                supplierCategoryService.searchSupplierCategories(
                        isActive,
                        search,
                        page,
                        size
                );

        ApiResponse<PageResponse<SupplierCategoryResponse>> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier categories retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> updateSupplierCategory(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateSupplierCategoryRequest request) {

        SupplierCategoryResponse response = supplierCategoryService.updateSupplierCategory(id, request);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category updated successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> activateSupplierCategory(
            @PathVariable @Positive Long id) {

        SupplierCategoryResponse response = supplierCategoryService.activateSupplierCategory(id);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category activated successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> deactivateSupplierCategory(
            @PathVariable @Positive Long id) {

        SupplierCategoryResponse response = supplierCategoryService.deactivateSupplierCategory(id);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category deactivated successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSupplierCategory(
            @PathVariable @Positive Long id) {

        supplierCategoryService.deleteSupplierCategory(id);

        ApiResponse<Void> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category deleted successfully.",
                        null
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @PatchMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<SupplierCategoryResponse>> restoreSupplierCategory(
            @PathVariable @Positive Long id) {

        SupplierCategoryResponse response = supplierCategoryService.restoreSupplierCategory(id);

        ApiResponse<SupplierCategoryResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category restored successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }
}
