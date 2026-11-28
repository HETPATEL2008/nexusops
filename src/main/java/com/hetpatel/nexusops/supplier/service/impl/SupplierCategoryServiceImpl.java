package com.hetpatel.nexusops.supplier.service.impl;

import com.hetpatel.nexusops.common.api.PageResponse;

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

import com.hetpatel.nexusops.supplier.service.SupplierCategoryService;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.domain.Specification;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SupplierCategoryServiceImpl implements SupplierCategoryService {

    private final SupplierCategoryRepository supplierCategoryRepository;
    private final SupplierCategoryMapper supplierCategoryMapper;

    private final SupplierCategoryAssignmentRepository supplierCategoryAssignmentRepository;

    @Override
    @Transactional
    public SupplierCategoryResponse createSupplierCategory(CreateSupplierCategoryRequest request) {

        if (request == null) {
            throw new BusinessException("Request must not be null");
        }

        String name = request.getName().trim();
        String code = request.getCode().trim().toUpperCase(Locale.ROOT);

        if (supplierCategoryRepository.existsByCode(code)) {
            log.warn(
                    "Supplier category creation failed: code already exists, code={}",
                    code
            );

            throw new ConflictException(
                    "Supplier category already exists with code: " + code
            );
        }

        if (supplierCategoryRepository.existsByNameIgnoreCase(name)) {
            log.warn(
                    "Supplier category creation failed: name already exists, name={}",
                    name
            );

            throw new ConflictException(
                    "Supplier category already exists with name: " + name
            );
        }

        SupplierCategory supplierCategory = supplierCategoryMapper.toEntity(request);

        supplierCategory.setName(name);
        supplierCategory.setCode(code);

        SupplierCategory savedSupplierCategory = supplierCategoryRepository.save(supplierCategory);

        log.info(
                "Supplier category created successfully: id={}, code={}",
                savedSupplierCategory.getId(),
                savedSupplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(savedSupplierCategory);
    }

    @Override
    public SupplierCategoryResponse getSupplierCategoryById(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        SupplierCategory supplierCategory =
                supplierCategoryRepository
                        .findById(id)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category retrieval failed: category not found, id={}",
                                    id
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with id: " + id
                            );
                        });

        log.debug(
                "Supplier category retrieved successfully: id={}, code={}",
                supplierCategory.getId(),
                supplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(supplierCategory);
    }

    @Override
    public SupplierCategoryResponse getSupplierCategoryByCode(String code) {

        if (code == null || code.isBlank()) {
            throw new BusinessException("Code must not be blank.");
        }

        String normalizedCode = code.trim().toUpperCase(Locale.ROOT);

        SupplierCategory supplierCategory =
                supplierCategoryRepository
                        .findByCode(normalizedCode)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category retrieval failed: category not found, code={}",
                                    normalizedCode
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with code: " + normalizedCode
                            );
                        });

        log.debug(
                "Supplier category retrieved successfully: id={}, code={}",
                supplierCategory.getId(),
                supplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(supplierCategory);
    }

    @Override
    public PageResponse<SupplierCategoryResponse> getAllSupplierCategories(
            int page,
            int size
    ) {

        if (page < 0) {
            throw new BusinessException("Page number must not be negative.");
        }

        if (size <= 0 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100.");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<SupplierCategory> categoryPage = supplierCategoryRepository.findAll(pageable);

        List<SupplierCategoryResponse> categories =
                categoryPage
                        .getContent()
                        .stream()
                        .map(supplierCategoryMapper::toResponse)
                        .toList();

        log.debug(
                "Retrieved supplier categories: page={}, size={}, totalElements={}",
                page,
                size,
                categoryPage.getTotalElements()
        );

        return new PageResponse<>(
                categories,
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalElements(),
                categoryPage.getTotalPages(),
                categoryPage.isLast()
        );
    }

    @Override
    public PageResponse<SupplierCategoryResponse> getActiveSupplierCategories(
            int page,
            int size
    ) {

        if (page < 0) {
            throw new BusinessException("Page number must not be negative.");
        }

        if (size <= 0 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100.");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<SupplierCategory> categoryPage = supplierCategoryRepository.findAllByIsActive(true, pageable);

        List<SupplierCategoryResponse> categories =
                categoryPage
                        .getContent()
                        .stream()
                        .map(supplierCategoryMapper::toResponse)
                        .toList();

        log.debug(
                "Retrieved active supplier categories: page={}, size={}, totalElements={}",
                page,
                size,
                categoryPage.getTotalElements()
        );

        return new PageResponse<>(
                categories,
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalElements(),
                categoryPage.getTotalPages(),
                categoryPage.isLast()
        );
    }

    @Override
    public PageResponse<SupplierCategoryResponse> searchSupplierCategories(
            Boolean isActive,
            String search,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new BusinessException("Page number must not be negative.");
        }

        if (size <= 0 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100.");
        }

        String searchTerm = search == null
                ? ""
                : search.trim();

        Specification<SupplierCategory> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    if (isActive != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("isActive"),
                                        isActive
                                )
                        );
                    }

                    if (!searchTerm.isBlank()) {

                        String pattern =
                                "%" + searchTerm.toLowerCase(Locale.ROOT) + "%";

                        predicates.add(
                                criteriaBuilder.or(
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(root.get("name")),
                                                pattern
                                        ),
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(root.get("code")),
                                                pattern
                                        ),
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(root.get("description")),
                                                pattern
                                        )
                                )
                        );
                    }

                    return criteriaBuilder.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        Pageable pageable = PageRequest.of(page, size);

        Page<SupplierCategory> categoryPage =
                supplierCategoryRepository.findAll(specification, pageable);

        List<SupplierCategoryResponse> content = categoryPage
                .getContent()
                .stream()
                .map(supplierCategoryMapper::toResponse)
                .toList();

        log.info(
                "Supplier categories retrieved: isActiveFilterProvided={}, searchProvided={}, page={}, size={}, totalElements={}",
                isActive != null,
                !searchTerm.isBlank(),
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalElements()
        );

        return new PageResponse<>(
                content,
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalElements(),
                categoryPage.getTotalPages(),
                categoryPage.isLast()
        );
    }

    @Override
    @Transactional
    public SupplierCategoryResponse updateSupplierCategory(
            Long id,
            UpdateSupplierCategoryRequest request
    ) {

        if (request == null) {
            throw new BusinessException("Request must not be null");
        }

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        SupplierCategory supplierCategory =
                supplierCategoryRepository
                        .findById(id)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category update failed: category not found, id={}",
                                    id
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with id: " + id
                            );
                        });

        if (request.getName() != null) {
            String name = request.getName().trim();

            supplierCategoryRepository.
                    findByNameIgnoreCase(name)
                            .filter(existingCategory ->
                                    !existingCategory.getId().equals(id)
                            )
                            .ifPresent(existingCategory -> {
                                log.warn(
                                        "Supplier category update failed: name already exists, id={}, name={}",
                                        id,
                                        name
                                );

                                throw new ConflictException(
                                        "Supplier category already exists with name: " + name
                                );
                            });
        }

        if (request.getCode() != null) {
            String code = request.getCode().trim().toUpperCase(Locale.ROOT);

            supplierCategoryRepository
                    .findByCode(code)
                            .filter(existingCategory ->
                                    !existingCategory.getId().equals(id)
                            )
                            .ifPresent(existingCategory -> {
                                log.warn(
                                        "Supplier category update failed: code already exists, id={}, code={}",
                                        id,
                                        code
                                );

                                throw new ConflictException(
                                        "Supplier category already exists with code: " + code
                                );
                            });
        }

        supplierCategoryMapper.updateEntity(request, supplierCategory);

        if (request.getName() != null) {
            supplierCategory.setName(request.getName().trim());
        }

        if (request.getCode() != null) {
            supplierCategory.setCode(request.getCode().trim().toUpperCase(Locale.ROOT));
        }

        SupplierCategory updatedSupplierCategory = supplierCategoryRepository.save(supplierCategory);

        log.info(
                "Supplier category updated successfully: id={}, code={}",
                updatedSupplierCategory.getId(),
                updatedSupplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(updatedSupplierCategory);
    }

    @Override
    @Transactional
    public SupplierCategoryResponse activateSupplierCategory(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        SupplierCategory supplierCategory =
                supplierCategoryRepository
                        .findById(id)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category activation failed: category not found, id={}",
                                    id
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with id: " + id
                            );
                        });

        if (Boolean.TRUE.equals(supplierCategory.getIsActive())) {
            log.warn(
                    "Supplier category activation failed: category is already active, id={}",
                    id
            );

            throw new ConflictException(
                    "Supplier category is already active with id: " + id
            );
        }

        supplierCategory.setIsActive(true);

        SupplierCategory activatedSupplierCategory = supplierCategoryRepository.save(supplierCategory);

        log.info(
                "Supplier category activated successfully: id={}, code={}",
                activatedSupplierCategory.getId(),
                activatedSupplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(activatedSupplierCategory);
    }

    @Override
    @Transactional
    public SupplierCategoryResponse deactivateSupplierCategory(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        SupplierCategory supplierCategory =
                supplierCategoryRepository
                        .findById(id)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category deactivation failed: category not found, id={}",
                                    id
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with id: " + id
                            );
                        });

        if (Boolean.FALSE.equals(supplierCategory.getIsActive())) {
            log.warn(
                    "Supplier category deactivation failed: category is already inactive, id={}",
                    id
            );

            throw new ConflictException(
                    "Supplier category is already inactive with id: " + id
            );
        }

        supplierCategory.setIsActive(false);

        SupplierCategory deactivatedSupplierCategory = supplierCategoryRepository.save(supplierCategory);

        log.info(
                "Supplier category deactivated successfully: id={}, code={}",
                deactivatedSupplierCategory.getId(),
                deactivatedSupplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(deactivatedSupplierCategory);
    }

    @Override
    @Transactional
    public void deleteSupplierCategory(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        SupplierCategory supplierCategory =
                supplierCategoryRepository
                        .findById(id)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category deletion failed: category not found, id={}",
                                    id
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with id: " + id
                            );
                        });

        if (supplierCategoryAssignmentRepository.existsByCategory_Id(id)) {
            log.warn(
                    "Supplier category deletion failed: active assignments exist, id={}, code={}",
                    id,
                    supplierCategory.getCode()
            );

            throw new ConflictException(
                    "Cannot delete supplier category because it is assigned to suppliers."
            );
        }

        supplierCategoryRepository.delete(supplierCategory);

        log.info(
                "Supplier category deleted successfully: id={}, code={}",
                id,
                supplierCategory.getCode()
        );
    }


    @Override
    @Transactional
    public SupplierCategoryResponse restoreSupplierCategory(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        boolean categoryExists = supplierCategoryRepository.existsIncludingDeleted(id) == 1;

        if (!categoryExists) {
            log.warn(
                    "Supplier category restoration failed: category not found, id={}",
                    id
            );

            throw new ResourceNotFoundException(
                    "Supplier category not found with id: " + id
            );
        }

        Boolean deleted =
                supplierCategoryRepository.findDeletedStatusById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Supplier category not found with id: " + id
                        ));

        if (!deleted) {
            log.warn(
                    "Supplier category restoration failed: category is not deleted, id={}",
                    id
            );

            throw new ConflictException(
                    "Supplier category is not deleted with id: " + id
            );
        }

        int restoredRows = supplierCategoryRepository.restoreById(id);

        if (restoredRows == 0) {
            log.warn(
                    "Supplier category restoration failed: no rows restored, id={}",
                    id
            );

            throw new ConflictException(
                    "Supplier category could not be restored with id: " + id
            );
        }

        SupplierCategory restoredSupplierCategory =
                supplierCategoryRepository
                        .findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Supplier category not found with id: " + id
                        ));

        log.info(
                "Supplier category restored successfully: id={}, code={}",
                restoredSupplierCategory.getId(),
                restoredSupplierCategory.getCode()
        );

        return supplierCategoryMapper.toResponse(restoredSupplierCategory);
    }
}
