package com.hetpatel.nexusops.supplier.service;

import com.hetpatel.nexusops.common.exception.BusinessException;
import com.hetpatel.nexusops.common.exception.ConflictException;
import com.hetpatel.nexusops.common.exception.ResourceNotFoundException;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryAssignmentRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryAssignmentResponse;

import com.hetpatel.nexusops.supplier.entity.Supplier;
import com.hetpatel.nexusops.supplier.entity.SupplierCategory;
import com.hetpatel.nexusops.supplier.entity.SupplierCategoryAssignment;
import com.hetpatel.nexusops.supplier.entity.SupplierRegistrationStatus;

import com.hetpatel.nexusops.supplier.mapper.SupplierCategoryAssignmentMapper;

import com.hetpatel.nexusops.supplier.repository.SupplierCategoryAssignmentRepository;
import com.hetpatel.nexusops.supplier.repository.SupplierCategoryRepository;
import com.hetpatel.nexusops.supplier.repository.SupplierRepository;

import com.hetpatel.nexusops.supplier.service.impl.SupplierCategoryAssignmentServiceImpl;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierCategoryAssignmentServiceImplTest {

    @Mock
    private SupplierCategoryAssignmentRepository supplierCategoryAssignmentRepository;

    @Mock
    private SupplierCategoryAssignmentMapper supplierCategoryAssignmentMapper;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private SupplierCategoryRepository supplierCategoryRepository;

    @InjectMocks
    private SupplierCategoryAssignmentServiceImpl supplierCategoryAssignmentService;

    private Supplier createVerifiedSupplier(Long id) {
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setRegistrationStatus(SupplierRegistrationStatus.VERIFIED);
        return supplier;
    }

    private SupplierCategory createActiveCategory(Long id) {
        SupplierCategory category = new SupplierCategory();
        category.setId(id);
        category.setName("Electronics");
        category.setCode("ELECTRONICS");
        category.setIsActive(true);
        return category;
    }

    private SupplierCategoryAssignmentResponse createResponse(Long id) {
        SupplierCategoryAssignmentResponse response = new SupplierCategoryAssignmentResponse();
        response.setId(id);
        response.setSupplierId(1L);
        response.setCategoryId(1L);
        return response;
    }

    private CreateSupplierCategoryAssignmentRequest createRequest(Long supplierId, Long categoryId) {
        CreateSupplierCategoryAssignmentRequest request =
                new CreateSupplierCategoryAssignmentRequest();
        request.setSupplierId(supplierId);
        request.setCategoryId(categoryId);
        return request;
    }

    @Test
    void assignCategoryToSupplier_shouldCreateAssignmentSuccessfully() {
        CreateSupplierCategoryAssignmentRequest request = createRequest(1L, 1L);

        Supplier supplier = createVerifiedSupplier(1L);
        SupplierCategory category = createActiveCategory(1L);

        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setSupplier(supplier);
        assignment.setCategory(category);

        SupplierCategoryAssignment saved = new SupplierCategoryAssignment();
        saved.setId(10L);
        saved.setSupplier(supplier);
        saved.setCategory(category);

        SupplierCategoryAssignmentResponse response = createResponse(10L);

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryAssignmentRepository.existsBySupplier_IdAndCategory_Id(1L, 1L))
                .thenReturn(false);
        when(supplierCategoryAssignmentRepository.findDeletedStatusBySupplierIdAndCategoryId(1L, 1L))
                .thenReturn(Optional.empty());
        when(supplierCategoryAssignmentMapper.toEntity(request)).thenReturn(assignment);
        when(supplierCategoryAssignmentRepository.save(assignment)).thenReturn(saved);
        when(supplierCategoryAssignmentMapper.toResponse(saved)).thenReturn(response);

        SupplierCategoryAssignmentResponse result =
                supplierCategoryAssignmentService.assignCategoryToSupplier(request);

        assertThat(result).isEqualTo(response);
        assertThat(assignment.getSupplier()).isEqualTo(supplier);
        assertThat(assignment.getCategory()).isEqualTo(category);

        verify(supplierCategoryAssignmentRepository).save(assignment);
    }

    @Test
    void assignCategoryToSupplier_shouldThrowBusinessExceptionWhenRequestIsNull() {
        assertThrows(
                BusinessException.class,
                () -> supplierCategoryAssignmentService.assignCategoryToSupplier(null)
        );

        verifyNoInteractions(supplierRepository, supplierCategoryRepository);
    }

    @Test
    void assignCategoryToSupplier_shouldThrowNotFoundWhenSupplierDoesNotExist() {
        CreateSupplierCategoryAssignmentRequest request = createRequest(99L, 1L);

        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryAssignmentService.assignCategoryToSupplier(request)
        );

        verify(supplierCategoryRepository, never()).findById(any());
    }

    @Test
    void assignCategoryToSupplier_shouldThrowNotFoundWhenCategoryDoesNotExist() {
        CreateSupplierCategoryAssignmentRequest request = createRequest(1L, 99L);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(createVerifiedSupplier(1L)));
        when(supplierCategoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryAssignmentService.assignCategoryToSupplier(request)
        );
    }

    @Test
    void assignCategoryToSupplier_shouldRejectUnverifiedSupplier() {
        CreateSupplierCategoryAssignmentRequest request = createRequest(1L, 1L);

        Supplier supplier = createVerifiedSupplier(1L);
        supplier.setRegistrationStatus(SupplierRegistrationStatus.PENDING_REVIEW);

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierCategoryRepository.findById(1L))
                .thenReturn(Optional.of(createActiveCategory(1L)));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryAssignmentService.assignCategoryToSupplier(request)
        );

        verify(supplierCategoryAssignmentRepository, never()).save(any());
    }

    @Test
    void assignCategoryToSupplier_shouldRejectInactiveCategory() {
        CreateSupplierCategoryAssignmentRequest request = createRequest(1L, 1L);

        SupplierCategory category = createActiveCategory(1L);
        category.setIsActive(false);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(createVerifiedSupplier(1L)));
        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryAssignmentService.assignCategoryToSupplier(request)
        );

        verify(supplierCategoryAssignmentRepository, never()).save(any());
    }

    @Test
    void assignCategoryToSupplier_shouldRejectExistingAssignment() {
        CreateSupplierCategoryAssignmentRequest request = createRequest(1L, 1L);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(createVerifiedSupplier(1L)));
        when(supplierCategoryRepository.findById(1L))
                .thenReturn(Optional.of(createActiveCategory(1L)));
        when(supplierCategoryAssignmentRepository.existsBySupplier_IdAndCategory_Id(1L, 1L))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryAssignmentService.assignCategoryToSupplier(request)
        );

        verify(supplierCategoryAssignmentRepository, never()).save(any());
    }

    @Test
    void getSupplierCategoryAssignmentById_shouldReturnAssignment() {
        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);

        SupplierCategoryAssignmentResponse response = createResponse(10L);

        when(supplierCategoryAssignmentRepository.findById(10L))
                .thenReturn(Optional.of(assignment));
        when(supplierCategoryAssignmentMapper.toResponse(assignment)).thenReturn(response);

        SupplierCategoryAssignmentResponse result =
                supplierCategoryAssignmentService.getSupplierCategoryAssignmentById(10L);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getSupplierCategoryAssignmentById_shouldThrowNotFoundWhenMissing() {
        when(supplierCategoryAssignmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryAssignmentService.getSupplierCategoryAssignmentById(99L)
        );
    }

    @Test
    void getCategoriesBySupplier_shouldReturnPaginatedAssignments() {
        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);

        SupplierCategoryAssignmentResponse response = createResponse(10L);

        Page<SupplierCategoryAssignment> page = new PageImpl<>(
                List.of(assignment),
                PageRequest.of(0, 10),
                1
        );

        when(supplierRepository.existsById(1L)).thenReturn(true);
        when(supplierCategoryAssignmentRepository.findAllBySupplier_Id(
                1L, PageRequest.of(0, 10)
        )).thenReturn(page);
        when(supplierCategoryAssignmentMapper.toResponse(assignment)).thenReturn(response);

        var result = supplierCategoryAssignmentService.getCategoriesBySupplier(1L, 0, 10);

        assertThat(result.content()).containsExactly(response);
        assertThat(result.totalElements()).isEqualTo(1);
    }

    @Test
    void getCategoriesBySupplier_shouldThrowNotFoundWhenSupplierDoesNotExist() {
        when(supplierRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryAssignmentService.getCategoriesBySupplier(99L, 0, 10)
        );
    }

    @Test
    void getSuppliersByCategory_shouldReturnPaginatedAssignments() {
        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);

        SupplierCategoryAssignmentResponse response = createResponse(10L);

        Page<SupplierCategoryAssignment> page = new PageImpl<>(
                List.of(assignment),
                PageRequest.of(0, 10),
                1
        );

        when(supplierCategoryRepository.existsById(1L)).thenReturn(true);
        when(supplierCategoryAssignmentRepository.findAllByCategory_Id(
                1L, PageRequest.of(0, 10)
        )).thenReturn(page);
        when(supplierCategoryAssignmentMapper.toResponse(assignment)).thenReturn(response);

        var result = supplierCategoryAssignmentService.getSuppliersByCategory(1L, 0, 10);

        assertThat(result.content()).containsExactly(response);
        assertThat(result.totalElements()).isEqualTo(1);
    }

    @Test
    void searchSupplierCategoryAssignments_shouldReturnMatchingAssignments() {
        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);

        SupplierCategoryAssignmentResponse response = createResponse(10L);

        Page<SupplierCategoryAssignment> page = new PageImpl<>(
                List.of(assignment),
                PageRequest.of(0, 10),
                1
        );

        when(supplierCategoryAssignmentRepository.findAll(
                any(Specification.class),
                eq(PageRequest.of(0, 10))
        )).thenReturn(page);
        when(supplierCategoryAssignmentMapper.toResponse(assignment)).thenReturn(response);

        var result = supplierCategoryAssignmentService.searchSupplierCategoryAssignments(
                null, null, "electronics", 0, 10
        );

        assertThat(result.content()).containsExactly(response);
    }

    @Test
    void removeCategoryFromSupplier_shouldDeleteExistingAssignment() {
        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);

        when(supplierCategoryAssignmentRepository.findBySupplier_IdAndCategory_Id(1L, 1L))
                .thenReturn(Optional.of(assignment));

        assertDoesNotThrow(
                () -> supplierCategoryAssignmentService.removeCategoryFromSupplier(1L, 1L)
        );

        verify(supplierCategoryAssignmentRepository)
                .delete(ArgumentMatchers.<SupplierCategoryAssignment>any());
    }

    @Test
    void removeCategoryFromSupplier_shouldThrowNotFoundWhenAssignmentDoesNotExist() {
        when(supplierCategoryAssignmentRepository.findBySupplier_IdAndCategory_Id(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryAssignmentService.removeCategoryFromSupplier(1L, 1L)
        );

        verify(supplierCategoryAssignmentRepository, never())
                .delete(ArgumentMatchers.<SupplierCategoryAssignment>any());
    }

    @Test
    void restoreSupplierCategoryAssignment_shouldRestoreEligibleAssignment() {
        Supplier supplier = createVerifiedSupplier(1L);
        SupplierCategory category = createActiveCategory(1L);

        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);
        assignment.setSupplier(supplier);
        assignment.setCategory(category);

        SupplierCategoryAssignmentResponse response = createResponse(10L);

        when(supplierCategoryAssignmentRepository.existsIncludingDeleted(10L)).thenReturn(1L);
        when(supplierCategoryAssignmentRepository.findDeletedStatusById(10L))
                .thenReturn(Optional.of(true));
        when(supplierCategoryAssignmentRepository.restoreById(10L)).thenReturn(1);
        when(supplierCategoryAssignmentRepository.findById(10L))
                .thenReturn(Optional.of(assignment));
        when(supplierCategoryAssignmentMapper.toResponse(assignment)).thenReturn(response);

        SupplierCategoryAssignmentResponse result =
                supplierCategoryAssignmentService.restoreSupplierCategoryAssignment(10L);

        assertThat(result).isEqualTo(response);
        verify(supplierCategoryAssignmentRepository).restoreById(10L);
    }

    @Test
    void restoreSupplierCategoryAssignment_shouldThrowNotFoundWhenAssignmentDoesNotExist() {
        when(supplierCategoryAssignmentRepository.existsIncludingDeleted(99L)).thenReturn(0L);

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryAssignmentService.restoreSupplierCategoryAssignment(99L)
        );

        verify(supplierCategoryAssignmentRepository, never()).restoreById(any());
    }

    @Test
    void restoreSupplierCategoryAssignment_shouldThrowConflictWhenAssignmentIsNotDeleted() {
        when(supplierCategoryAssignmentRepository.existsIncludingDeleted(10L)).thenReturn(1L);
        when(supplierCategoryAssignmentRepository.findDeletedStatusById(10L))
                .thenReturn(Optional.of(false));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryAssignmentService.restoreSupplierCategoryAssignment(10L)
        );

        verify(supplierCategoryAssignmentRepository, never()).restoreById(any());
    }

    @Test
    void restoreSupplierCategoryAssignment_shouldRejectUnverifiedSupplier() {
        Supplier supplier = createVerifiedSupplier(1L);
        supplier.setRegistrationStatus(SupplierRegistrationStatus.PENDING_REVIEW);

        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);
        assignment.setSupplier(supplier);
        assignment.setCategory(createActiveCategory(1L));

        when(supplierCategoryAssignmentRepository.existsIncludingDeleted(10L)).thenReturn(1L);
        when(supplierCategoryAssignmentRepository.findDeletedStatusById(10L))
                .thenReturn(Optional.of(true));
        when(supplierCategoryAssignmentRepository.restoreById(10L)).thenReturn(1);
        when(supplierCategoryAssignmentRepository.findById(10L))
                .thenReturn(Optional.of(assignment));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryAssignmentService.restoreSupplierCategoryAssignment(10L)
        );
    }

    @Test
    void restoreSupplierCategoryAssignment_shouldRejectInactiveCategory() {
        SupplierCategory category = createActiveCategory(1L);
        category.setIsActive(false);

        SupplierCategoryAssignment assignment = new SupplierCategoryAssignment();
        assignment.setId(10L);
        assignment.setSupplier(createVerifiedSupplier(1L));
        assignment.setCategory(category);

        when(supplierCategoryAssignmentRepository.existsIncludingDeleted(10L)).thenReturn(1L);
        when(supplierCategoryAssignmentRepository.findDeletedStatusById(10L))
                .thenReturn(Optional.of(true));
        when(supplierCategoryAssignmentRepository.restoreById(10L)).thenReturn(1);
        when(supplierCategoryAssignmentRepository.findById(10L))
                .thenReturn(Optional.of(assignment));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryAssignmentService.restoreSupplierCategoryAssignment(10L)
        );
    }
}
