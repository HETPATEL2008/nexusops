package com.hetpatel.nexusops.supplier.repository;

import com.hetpatel.nexusops.supplier.entity.SupplierCategoryAssignment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface SupplierCategoryAssignmentRepository extends JpaRepository<SupplierCategoryAssignment, Long>,
                                                              JpaSpecificationExecutor<SupplierCategoryAssignment> {

    boolean existsByCategory_Id(Long categoryId);

    boolean existsBySupplier_IdAndCategory_Id(
            Long supplierId,
            Long categoryId
    );

    Optional<SupplierCategoryAssignment> findBySupplier_IdAndCategory_Id(
            Long supplierId,
            Long categoryId
    );

    Page<SupplierCategoryAssignment> findAllBySupplier_Id(
            Long supplierId,
            Pageable pageable
    );

    Page<SupplierCategoryAssignment> findAllByCategory_Id(
            Long categoryId,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT deleted
                    FROM supplier_category_assignments
                    WHERE id = :id
                    """,
            nativeQuery = true
    )
    Optional<Boolean> findDeletedStatusById(@Param("id") Long id);

    @Query(
            value = """
                    SELECT deleted
                    FROM supplier_category_assignments
                    WHERE supplier_id = :supplierId
                      AND category_id = :categoryId
                    """,
            nativeQuery = true
    )
    Optional<Boolean> findDeletedStatusBySupplierIdAndCategoryId(
            @Param("supplierId") Long supplierId,
            @Param("categoryId") Long categoryId
    );

    @Query(
            value = """
                SELECT id
                FROM supplier_category_assignments
                WHERE supplier_id = :supplierId
                  AND category_id = :categoryId
                  AND deleted = TRUE
                """,
            nativeQuery = true
    )
    Optional<Long> findDeletedAssignmentId(
            @Param("supplierId") Long supplierId,
            @Param("categoryId") Long categoryId
    );

    @Query(
            value = """
                    SELECT EXISTS(
                        SELECT 1
                        FROM supplier_category_assignments
                        WHERE id = :id
                    )
                    """,
            nativeQuery = true
    )
    long existsIncludingDeleted(@Param("id") Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(
            value = """
                    UPDATE supplier_category_assignments
                    SET deleted = FALSE,
                        deleted_at = NULL
                    WHERE id = :id
                      AND deleted = TRUE
                    """,
            nativeQuery = true
    )
    int restoreById(@Param("id") Long id);
}
