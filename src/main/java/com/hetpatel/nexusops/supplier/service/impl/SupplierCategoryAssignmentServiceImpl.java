package com.hetpatel.nexusops.supplier.service.impl;

import com.hetpatel.nexusops.common.api.PageResponse;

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

import com.hetpatel.nexusops.supplier.service.SupplierCategoryAssignmentService;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SupplierCategoryAssignmentServiceImpl implements SupplierCategoryAssignmentService {

    private final SupplierCategoryAssignmentRepository supplierCategoryAssignmentRepository;
    private final SupplierCategoryAssignmentMapper supplierCategoryAssignmentMapper;

    private final SupplierRepository supplierRepository;
    private final SupplierCategoryRepository supplierCategoryRepository;


    @Override
    @Transactional
    public SupplierCategoryAssignmentResponse assignCategoryToSupplier(
            CreateSupplierCategoryAssignmentRequest request
    ) {

        if (request == null) {
            throw new BusinessException("Request must not be null.");
        }

        Long supplierId = request.getSupplierId();
        Long categoryId = request.getCategoryId();

        if (supplierId == null || supplierId <= 0) {
            throw new BusinessException("Supplier id must be a positive value.");
        }

        if (categoryId == null || categoryId <= 0) {
            throw new BusinessException("Category id must be a positive value.");
        }

        Supplier supplier =
                supplierRepository
                        .findById(supplierId)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category assignment failed: supplier not found, supplierId={}",
                                    supplierId
                            );

                            return new ResourceNotFoundException(
                                    "Supplier not found with id: " + supplierId
                            );
                        });

        SupplierCategory category =
                supplierCategoryRepository
                        .findById(categoryId)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category assignment failed: category not found, categoryId={}",
                                    categoryId
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category not found with id: " + categoryId
                            );
                        });

        if (supplier.getRegistrationStatus() != SupplierRegistrationStatus.VERIFIED) {

            log.warn(
                    "Supplier category assignment failed: supplier is not verified, supplierId={}, status={}",
                    supplierId,
                    supplier.getRegistrationStatus()
            );

            throw new ConflictException(
                    "Only verified suppliers can be assigned categories."
            );
        }

        if (!Boolean.TRUE.equals(category.getIsActive())) {

            log.warn(
                    "Supplier category assignment failed: category is inactive, categoryId={}, code={}",
                    categoryId,
                    category.getCode()
            );

            throw new ConflictException(
                    "Cannot assign an inactive supplier category."
            );
        }

        if (supplierCategoryAssignmentRepository.existsBySupplier_IdAndCategory_Id(supplierId, categoryId)) {

            log.warn(
                    "Supplier category assignment failed: assignment already exists, supplierId={}, categoryId={}",
                    supplierId,
                    categoryId
            );

            throw new ConflictException(
                    "Supplier is already assigned to this category."
            );
        }

        Optional<Boolean> deletedStatus =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusBySupplierIdAndCategoryId(
                                supplierId,
                                categoryId
                        );

        if (deletedStatus.isPresent() && deletedStatus.get()) {

            Long assignmentId =
                    supplierCategoryAssignmentRepository
                            .findDeletedAssignmentId(supplierId, categoryId)
                            .orElseThrow(() -> new ConflictException(
                                    "Deleted supplier category assignment could not be found."
                            ));

            int restoredRows = supplierCategoryAssignmentRepository.restoreById(assignmentId);

            if (restoredRows == 0) {
                throw new ConflictException(
                        "Supplier category assignment could not be restored."
                );
            }

            SupplierCategoryAssignment restoredAssignment =
                    supplierCategoryAssignmentRepository
                            .findById(assignmentId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Supplier category assignment not found with id: "
                                            + assignmentId
                            ));

            log.info(
                    "Supplier category assignment restored successfully: id={}, supplierId={}, categoryId={}",
                    restoredAssignment.getId(),
                    supplierId,
                    categoryId
            );

            return supplierCategoryAssignmentMapper.toResponse(restoredAssignment);
        }

        SupplierCategoryAssignment assignment = supplierCategoryAssignmentMapper.toEntity(request);

        assignment.setSupplier(supplier);
        assignment.setCategory(category);

        SupplierCategoryAssignment savedAssignment = supplierCategoryAssignmentRepository.save(assignment);

        log.info(
                "Supplier category assigned successfully: id={}, supplierId={}, categoryId={}",
                savedAssignment.getId(),
                supplierId,
                categoryId
        );

        return supplierCategoryAssignmentMapper.toResponse(savedAssignment);
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierCategoryAssignmentResponse getSupplierCategoryAssignmentById(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException("Id must be a positive value.");
        }

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository
                        .findById(id)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category assignment retrieval failed: assignment not found, id={}",
                                    id
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category assignment not found with id: " + id
                            );
                        });

        return supplierCategoryAssignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SupplierCategoryAssignmentResponse> getCategoriesBySupplier(
            Long supplierId,
            int page,
            int size
    ) {

        if (supplierId == null || supplierId <= 0) {
            throw new BusinessException("Supplier id must be a positive value.");
        }

        if (page < 0) {
            throw new BusinessException("Page number must not be negative.");
        }

        if (size <= 0 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100.");
        }

        if (!supplierRepository.existsById(supplierId)) {
            log.warn(
                    "Supplier category retrieval failed: supplier not found, supplierId={}",
                    supplierId
            );

            throw new ResourceNotFoundException(
                    "Supplier not found with id: " + supplierId
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<SupplierCategoryAssignment> assignments =
                supplierCategoryAssignmentRepository
                        .findAllBySupplier_Id(supplierId, pageable);

        List<SupplierCategoryAssignmentResponse> responses =
                assignments
                        .getContent()
                        .stream()
                        .map(supplierCategoryAssignmentMapper::toResponse)
                        .toList();

        return new PageResponse<>(
                responses,
                assignments.getNumber(),
                assignments.getSize(),
                assignments.getTotalElements(),
                assignments.getTotalPages(),
                assignments.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SupplierCategoryAssignmentResponse> getSuppliersByCategory(
            Long categoryId,
            int page,
            int size
    ) {

        if (categoryId == null || categoryId <= 0) {
            throw new BusinessException("Category id must be a positive value.");
        }

        if (page < 0) {
            throw new BusinessException("Page number must not be negative.");
        }

        if (size <= 0 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100.");
        }

        if (!supplierCategoryRepository.existsById(categoryId)) {
            log.warn(
                    "Supplier retrieval by category failed: category not found, categoryId={}",
                    categoryId
            );

            throw new ResourceNotFoundException(
                    "Supplier category not found with id: " + categoryId
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<SupplierCategoryAssignment> assignments =
                supplierCategoryAssignmentRepository
                        .findAllByCategory_Id(categoryId, pageable);

        List<SupplierCategoryAssignmentResponse> responses =
                assignments
                        .getContent()
                        .stream()
                        .map(supplierCategoryAssignmentMapper::toResponse)
                        .toList();

        return new PageResponse<>(
                responses,
                assignments.getNumber(),
                assignments.getSize(),
                assignments.getTotalElements(),
                assignments.getTotalPages(),
                assignments.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SupplierCategoryAssignmentResponse> searchSupplierCategoryAssignments(
            Long supplierId,
            Long categoryId,
            String search,
            int page,
            int size
    ) {

        if (supplierId != null && supplierId <= 0) {
            throw new BusinessException("Supplier id must be a positive value.");
        }

        if (categoryId != null && categoryId <= 0) {
            throw new BusinessException("Category id must be a positive value.");
        }

        if (page < 0) {
            throw new BusinessException("Page number must not be negative.");
        }

        if (size <= 0 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100.");
        }

        if (supplierId != null && !supplierRepository.existsById(supplierId)) {
            throw new ResourceNotFoundException(
                    "Supplier not found with id: " + supplierId
            );
        }

        if (categoryId != null && !supplierCategoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    "Supplier category not found with id: " + categoryId
            );
        }

        String searchTerm = search == null
                ? ""
                : search.trim();

        Specification<SupplierCategoryAssignment> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    if (supplierId != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("supplier").get("id"),
                                        supplierId
                                )
                        );
                    }

                    if (categoryId != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("category").get("id"),
                                        categoryId
                                )
                        );
                    }

                    if (!searchTerm.isBlank()) {

                        String pattern =
                                "%" + searchTerm.toLowerCase(Locale.ROOT) + "%";

                        Join<SupplierCategoryAssignment, Supplier> supplierJoin =
                                root.join("supplier", JoinType.INNER);

                        Join<SupplierCategoryAssignment, SupplierCategory> categoryJoin =
                                root.join("category", JoinType.INNER);

                        predicates.add(
                                criteriaBuilder.or(
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(
                                                        supplierJoin.get("legalName")
                                                ),
                                                pattern
                                        ),
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(
                                                        supplierJoin.get("displayName")
                                                ),
                                                pattern
                                        ),
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(
                                                        supplierJoin.get("supplierCode")
                                                ),
                                                pattern
                                        ),
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(
                                                        categoryJoin.get("name")
                                                ),
                                                pattern
                                        ),
                                        criteriaBuilder.like(
                                                criteriaBuilder.lower(
                                                        categoryJoin.get("code")
                                                ),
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

        Page<SupplierCategoryAssignment> assignmentPage =
                supplierCategoryAssignmentRepository.findAll(
                        specification,
                        pageable
                );

        List<SupplierCategoryAssignmentResponse> content =
                assignmentPage
                    .getContent()
                    .stream()
                    .map(supplierCategoryAssignmentMapper::toResponse)
                    .toList();

        log.info(
                "Supplier category assignments retrieved: supplierFilterProvided={}, categoryFilterProvided={}, searchProvided={}, page={}, size={}, totalElements={}",
                supplierId != null,
                categoryId != null,
                !searchTerm.isBlank(),
                assignmentPage.getNumber(),
                assignmentPage.getSize(),
                assignmentPage.getTotalElements()
        );

        return new PageResponse<>(
                content,
                assignmentPage.getNumber(),
                assignmentPage.getSize(),
                assignmentPage.getTotalElements(),
                assignmentPage.getTotalPages(),
                assignmentPage.isLast()
        );
    }

    @Override
    @Transactional
    public void removeCategoryFromSupplier(Long supplierId, Long categoryId) {

        if (supplierId == null || supplierId <= 0) {
            throw new BusinessException("Supplier id must be a positive value.");
        }

        if (categoryId == null || categoryId <= 0) {
            throw new BusinessException("Category id must be a positive value.");
        }

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository
                        .findBySupplier_IdAndCategory_Id(supplierId, categoryId)
                        .orElseThrow(() -> {
                            log.warn(
                                    "Supplier category removal failed: active assignment not found, supplierId={}, categoryId={}",
                                    supplierId,
                                    categoryId
                            );

                            return new ResourceNotFoundException(
                                    "Supplier category assignment not found for supplier id: "
                                            + supplierId
                                            + " and category id: "
                                            + categoryId
                            );
                        });

        supplierCategoryAssignmentRepository.delete(assignment);

        log.info(
                "Supplier category removed successfully: assignmentId={}, supplierId={}, categoryId={}",
                assignment.getId(),
                supplierId,
                categoryId
        );
    }

    @Transactional
    @Override
    public SupplierCategoryAssignmentResponse restoreSupplierCategoryAssignment(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Assignment ID must be a positive value.");
        }

        if (supplierCategoryAssignmentRepository.existsIncludingDeleted(id) == 0L) {
            throw new ResourceNotFoundException(
                    "Supplier category assignment not found with id: " + id
            );
        }

        Boolean deleted = supplierCategoryAssignmentRepository
                .findDeletedStatusById(id)
                .orElse(false);

        if (!deleted) {
            throw new ConflictException(
                    "Supplier category assignment is not deleted with id: " + id
            );
        }

        int restored = supplierCategoryAssignmentRepository.restoreById(id);

        if (restored == 0) {
            throw new ConflictException(
                    "Unable to restore supplier category assignment with id: " + id
            );
        }

        SupplierCategoryAssignment assignment = supplierCategoryAssignmentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier category assignment not found with id: " + id
                ));

        if (assignment.getSupplier().getRegistrationStatus()
                != SupplierRegistrationStatus.VERIFIED) {
            throw new ConflictException(
                    "Only verified suppliers can have category assignments."
            );
        }

        if (!Boolean.TRUE.equals(assignment.getCategory().getIsActive())) {
            throw new ConflictException(
                    "Cannot restore an assignment for an inactive supplier category."
            );
        }

        return supplierCategoryAssignmentMapper.toResponse(assignment);
    }
}
