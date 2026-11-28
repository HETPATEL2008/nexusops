package com.hetpatel.nexusops.supplier.service;

import com.hetpatel.nexusops.common.exception.BusinessException;
import com.hetpatel.nexusops.common.exception.ConflictException;
import com.hetpatel.nexusops.common.exception.ResourceNotFoundException;

import com.hetpatel.nexusops.supplier.dto.request.CreateSupplierCategoryRequest;
import com.hetpatel.nexusops.supplier.dto.request.UpdateSupplierCategoryRequest;

import com.hetpatel.nexusops.supplier.dto.response.SupplierCategoryResponse;
import com.hetpatel.nexusops.supplier.entity.SupplierCategory;

import com.hetpatel.nexusops.supplier.mapper.SupplierCategoryMapper;

import com.hetpatel.nexusops.supplier.repository.SupplierCategoryAssignmentRepository;
import com.hetpatel.nexusops.supplier.repository.SupplierCategoryRepository;

import com.hetpatel.nexusops.supplier.service.impl.SupplierCategoryServiceImpl;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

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
class SupplierCategoryServiceImplTest {

    @Mock
    private SupplierCategoryRepository supplierCategoryRepository;

    @Mock
    private SupplierCategoryMapper supplierCategoryMapper;

    @Mock
    private SupplierCategoryAssignmentRepository supplierCategoryAssignmentRepository;

    @InjectMocks
    private SupplierCategoryServiceImpl supplierCategoryService;

    private SupplierCategory createCategory(Long id, String name, String code, boolean active) {
        SupplierCategory category = new SupplierCategory();
        category.setId(id);
        category.setName(name);
        category.setCode(code);
        category.setDescription("Test description");
        category.setIsActive(active);
        return category;
    }

    private SupplierCategoryResponse createResponse(Long id, String name, String code) {
        SupplierCategoryResponse response = new SupplierCategoryResponse();
        response.setId(id);
        response.setName(name);
        response.setCode(code);
        return response;
    }

    @Test
    void createSupplierCategory_shouldCreateCategorySuccessfully() {
        CreateSupplierCategoryRequest request = new CreateSupplierCategoryRequest();
        request.setName("  Electronics  ");
        request.setCode("  electronics  ");
        request.setDescription("Electronic products");

        SupplierCategory category = createCategory(null, "Electronics", "ELECTRONICS", true);
        SupplierCategory saved = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        when(supplierCategoryRepository.existsByCode("ELECTRONICS")).thenReturn(false);
        when(supplierCategoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(false);
        when(supplierCategoryMapper.toEntity(request)).thenReturn(category);
        when(supplierCategoryRepository.save(category)).thenReturn(saved);
        when(supplierCategoryMapper.toResponse(saved)).thenReturn(response);

        SupplierCategoryResponse result = supplierCategoryService.createSupplierCategory(request);

        assertThat(result).isEqualTo(response);
        assertThat(category.getName()).isEqualTo("Electronics");
        assertThat(category.getCode()).isEqualTo("ELECTRONICS");

        verify(supplierCategoryRepository).save(category);
        verify(supplierCategoryMapper).toResponse(saved);
    }

    @Test
    void createSupplierCategory_shouldThrowBusinessExceptionWhenRequestIsNull() {
        assertThrows(
                BusinessException.class,
                () -> supplierCategoryService.createSupplierCategory(null)
        );

        verifyNoInteractions(supplierCategoryMapper);
        verify(supplierCategoryRepository, never()).save(any());
    }

    @Test
    void createSupplierCategory_shouldThrowConflictWhenCodeAlreadyExists() {
        CreateSupplierCategoryRequest request = new CreateSupplierCategoryRequest();
        request.setName("Electronics");
        request.setCode("ELECTRONICS");

        when(supplierCategoryRepository.existsByCode("ELECTRONICS")).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.createSupplierCategory(request)
        );

        verify(supplierCategoryRepository, never()).save(any());
    }

    @Test
    void createSupplierCategory_shouldThrowConflictWhenNameAlreadyExists() {
        CreateSupplierCategoryRequest request = new CreateSupplierCategoryRequest();
        request.setName("Electronics");
        request.setCode("ELECTRONICS");

        when(supplierCategoryRepository.existsByCode("ELECTRONICS")).thenReturn(false);
        when(supplierCategoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.createSupplierCategory(request)
        );

        verify(supplierCategoryRepository, never()).save(any());
    }

    @Test
    void getSupplierCategoryById_shouldReturnCategory() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        SupplierCategoryResponse result = supplierCategoryService.getSupplierCategoryById(1L);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getSupplierCategoryById_shouldThrowBusinessExceptionForInvalidId() {
        assertThrows(
                BusinessException.class,
                () -> supplierCategoryService.getSupplierCategoryById(0L)
        );

        verify(supplierCategoryRepository, never()).findById(any());
    }

    @Test
    void getSupplierCategoryById_shouldThrowNotFoundWhenCategoryDoesNotExist() {
        when(supplierCategoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryService.getSupplierCategoryById(99L)
        );
    }

    @Test
    void getSupplierCategoryByCode_shouldNormalizeCodeAndReturnCategory() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        when(supplierCategoryRepository.findByCode("ELECTRONICS"))
                .thenReturn(Optional.of(category));
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        SupplierCategoryResponse result =
                supplierCategoryService.getSupplierCategoryByCode(" electronics ");

        assertThat(result).isEqualTo(response);
        verify(supplierCategoryRepository).findByCode("ELECTRONICS");
    }

    @Test
    void getSupplierCategoryByCode_shouldThrowBusinessExceptionForBlankCode() {
        assertThrows(
                BusinessException.class,
                () -> supplierCategoryService.getSupplierCategoryByCode("  ")
        );

        verify(supplierCategoryRepository, never()).findByCode(anyString());
    }

    @Test
    void getSupplierCategoryByCode_shouldThrowNotFoundWhenCodeDoesNotExist() {
        when(supplierCategoryRepository.findByCode("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryService.getSupplierCategoryByCode("UNKNOWN")
        );
    }

    @Test
    void getAllSupplierCategories_shouldReturnPaginatedCategories() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        Page<SupplierCategory> page = new PageImpl<>(
                List.of(category),
                PageRequest.of(0, 10),
                1
        );

        when(supplierCategoryRepository.findAll(PageRequest.of(0, 10))).thenReturn(page);
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        var result = supplierCategoryService.getAllSupplierCategories(0, 10);

        assertThat(result.content()).containsExactly(response);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
    }

    @Test
    void getActiveSupplierCategories_shouldReturnOnlyActiveCategories() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        Page<SupplierCategory> page = new PageImpl<>(
                List.of(category),
                PageRequest.of(0, 10),
                1
        );

        when(supplierCategoryRepository.findAllByIsActive(true, PageRequest.of(0, 10)))
                .thenReturn(page);
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        var result = supplierCategoryService.getActiveSupplierCategories(0, 10);

        assertThat(result.content()).containsExactly(response);
        verify(supplierCategoryRepository).findAllByIsActive(true, PageRequest.of(0, 10));
    }

    @Test
    void searchSupplierCategories_shouldReturnMatchingCategories() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        Page<SupplierCategory> page = new PageImpl<>(
                List.of(category),
                PageRequest.of(0, 10),
                1
        );

        when(supplierCategoryRepository.findAll(
                any(Specification.class),
                eq(PageRequest.of(0, 10))
        )).thenReturn(page);

        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        var result = supplierCategoryService.searchSupplierCategories(
                true, " electronics ", 0, 10
        );

        assertThat(result.content()).containsExactly(response);
        assertThat(result.totalElements()).isEqualTo(1);
    }

    @Test
    void getAllSupplierCategories_shouldRejectInvalidPageSize() {
        assertThrows(
                BusinessException.class,
                () -> supplierCategoryService.getAllSupplierCategories(0, 101)
        );

        verify(supplierCategoryRepository, never()).findAll(any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void updateSupplierCategory_shouldUpdateCategorySuccessfully() {
        UpdateSupplierCategoryRequest request = new UpdateSupplierCategoryRequest();
        request.setName("  Updated Electronics  ");
        request.setCode("  updated-electronics ");

        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response =
                createResponse(1L, "Updated Electronics", "UPDATED-ELECTRONICS");

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryRepository.findByNameIgnoreCase("Updated Electronics"))
                .thenReturn(Optional.empty());
        when(supplierCategoryRepository.findByCode("UPDATED-ELECTRONICS"))
                .thenReturn(Optional.empty());
        when(supplierCategoryRepository.save(category)).thenReturn(category);
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        doAnswer(invocation -> {
            category.setName(request.getName());
            category.setCode(request.getCode());
            return null;
        }).when(supplierCategoryMapper).updateEntity(request, category);

        SupplierCategoryResponse result =
                supplierCategoryService.updateSupplierCategory(1L, request);

        assertThat(result).isEqualTo(response);
        assertThat(category.getName()).isEqualTo("Updated Electronics");
        assertThat(category.getCode()).isEqualTo("UPDATED-ELECTRONICS");
    }

    @Test
    void updateSupplierCategory_shouldThrowConflictWhenNameAlreadyExists() {
        UpdateSupplierCategoryRequest request = new UpdateSupplierCategoryRequest();
        request.setName("Raw Materials");

        SupplierCategory current = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategory existing = createCategory(2L, "Raw Materials", "RAW", true);

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(current));
        when(supplierCategoryRepository.findByNameIgnoreCase("Raw Materials"))
                .thenReturn(Optional.of(existing));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.updateSupplierCategory(1L, request)
        );

        verify(supplierCategoryRepository, never()).save(any());
    }

    @Test
    void activateSupplierCategory_shouldActivateInactiveCategory() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", false);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryRepository.save(category)).thenReturn(category);
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        SupplierCategoryResponse result = supplierCategoryService.activateSupplierCategory(1L);

        assertThat(category.getIsActive()).isTrue();
        assertThat(result).isEqualTo(response);
    }

    @Test
    void activateSupplierCategory_shouldThrowConflictWhenAlreadyActive() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.activateSupplierCategory(1L)
        );

        verify(supplierCategoryRepository, never()).save(any());
    }

    @Test
    void deactivateSupplierCategory_shouldDeactivateActiveCategory() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryRepository.save(category)).thenReturn(category);
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        SupplierCategoryResponse result = supplierCategoryService.deactivateSupplierCategory(1L);

        assertThat(category.getIsActive()).isFalse();
        assertThat(result).isEqualTo(response);
    }

    @Test
    void deactivateSupplierCategory_shouldThrowConflictWhenAlreadyInactive() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", false);
        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.deactivateSupplierCategory(1L)
        );

        verify(supplierCategoryRepository, never()).save(any());
    }

    @Test
    void deleteSupplierCategory_shouldDeleteWhenNoAssignmentsExist() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryAssignmentRepository.existsByCategory_Id(1L)).thenReturn(false);

        assertDoesNotThrow(() -> supplierCategoryService.deleteSupplierCategory(1L));

        verify(supplierCategoryRepository).delete(category);
    }

    @Test
    void deleteSupplierCategory_shouldThrowConflictWhenAssignmentsExist() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);

        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryAssignmentRepository.existsByCategory_Id(1L)).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.deleteSupplierCategory(1L)
        );

        verify(supplierCategoryRepository, never()).delete(category);
    }

    @Test
    void restoreSupplierCategory_shouldRestoreDeletedCategory() {
        SupplierCategory category = createCategory(1L, "Electronics", "ELECTRONICS", true);
        SupplierCategoryResponse response = createResponse(1L, "Electronics", "ELECTRONICS");

        when(supplierCategoryRepository.existsIncludingDeleted(1L)).thenReturn(1L);
        when(supplierCategoryRepository.findDeletedStatusById(1L)).thenReturn(Optional.of(true));
        when(supplierCategoryRepository.restoreById(1L)).thenReturn(1);
        when(supplierCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierCategoryMapper.toResponse(category)).thenReturn(response);

        SupplierCategoryResponse result = supplierCategoryService.restoreSupplierCategory(1L);

        assertThat(result).isEqualTo(response);
        verify(supplierCategoryRepository).restoreById(1L);
    }

    @Test
    void restoreSupplierCategory_shouldThrowNotFoundWhenCategoryDoesNotExist() {
        when(supplierCategoryRepository.existsIncludingDeleted(99L)).thenReturn(0L);

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierCategoryService.restoreSupplierCategory(99L)
        );

        verify(supplierCategoryRepository, never()).restoreById(any());
    }

    @Test
    void restoreSupplierCategory_shouldThrowConflictWhenCategoryIsNotDeleted() {
        when(supplierCategoryRepository.existsIncludingDeleted(1L)).thenReturn(1L);
        when(supplierCategoryRepository.findDeletedStatusById(1L)).thenReturn(Optional.of(false));

        assertThrows(
                ConflictException.class,
                () -> supplierCategoryService.restoreSupplierCategory(1L)
        );

        verify(supplierCategoryRepository, never()).restoreById(any());
    }
}
