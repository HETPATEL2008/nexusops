package com.hetpatel.nexusops.supplier.controller;

import com.hetpatel.nexusops.common.api.ApiResponse;
import com.hetpatel.nexusops.common.api.ApiStatus;
import com.hetpatel.nexusops.common.api.PageResponse;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryAssignmentRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryAssignmentResponse;

import com.hetpatel.nexusops.supplier.service.SupplierCategoryAssignmentService;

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
@RequestMapping("/api/v1/supplier-category-assignments")
@Validated
@RequiredArgsConstructor
public class SupplierCategoryAssignmentController {

    private final SupplierCategoryAssignmentService supplierCategoryAssignmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<SupplierCategoryAssignmentResponse>> assignCategoryToSupplier(
            @Valid @RequestBody CreateSupplierCategoryAssignmentRequest request) {

        SupplierCategoryAssignmentResponse response =
                supplierCategoryAssignmentService.assignCategoryToSupplier(request);

        ApiResponse<SupplierCategoryAssignmentResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.CREATED,
                        "Supplier category assigned successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplierCategoryAssignmentResponse>> getSupplierCategoryAssignmentById(
            @PathVariable @Positive Long id) {

        SupplierCategoryAssignmentResponse response =
                supplierCategoryAssignmentService.getSupplierCategoryAssignmentById(id);

        ApiResponse<SupplierCategoryAssignmentResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category assignment retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<ApiResponse<PageResponse<SupplierCategoryAssignmentResponse>>> getCategoriesBySupplier(
            @PathVariable @Positive Long supplierId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size) {

        PageResponse<SupplierCategoryAssignmentResponse> response =
                supplierCategoryAssignmentService.getCategoriesBySupplier(
                        supplierId,
                        page,
                        size
                );

        ApiResponse<PageResponse<SupplierCategoryAssignmentResponse>> apiResponse =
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

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<PageResponse<SupplierCategoryAssignmentResponse>>> getSuppliersByCategory(
            @PathVariable @Positive Long categoryId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size) {

        PageResponse<SupplierCategoryAssignmentResponse> response =
                supplierCategoryAssignmentService.getSuppliersByCategory(
                        categoryId,
                        page,
                        size
                );

        ApiResponse<PageResponse<SupplierCategoryAssignmentResponse>> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Suppliers by category retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<SupplierCategoryAssignmentResponse>>> searchSupplierCategoryAssignments(
            @RequestParam(required = false) @Positive Long supplierId,
            @RequestParam(required = false) @Positive Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size) {

        PageResponse<SupplierCategoryAssignmentResponse> response =
                supplierCategoryAssignmentService.searchSupplierCategoryAssignments(
                        supplierId,
                        categoryId,
                        search,
                        page,
                        size
                );

        ApiResponse<PageResponse<SupplierCategoryAssignmentResponse>> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category assignments retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @DeleteMapping("/supplier/{supplierId}/category/{categoryId}")
    public ResponseEntity<ApiResponse<Void>> removeCategoryFromSupplier(
            @PathVariable @Positive Long supplierId,
            @PathVariable @Positive Long categoryId) {

        supplierCategoryAssignmentService.removeCategoryFromSupplier(
                supplierId,
                categoryId
        );

        ApiResponse<Void> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category removed successfully.",
                        null
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @PatchMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<SupplierCategoryAssignmentResponse>> restoreSupplierCategoryAssignment(
            @PathVariable @Positive Long id) {

        SupplierCategoryAssignmentResponse response =
                supplierCategoryAssignmentService.restoreSupplierCategoryAssignment(id);

        ApiResponse<SupplierCategoryAssignmentResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Supplier category assignment restored successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }
}
