package com.hetpatel.nexusops.supplier.repository;

import com.hetpatel.nexusops.supplier.entity.SupplierCategory;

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
public interface SupplierCategoryRepository extends JpaRepository<SupplierCategory, Long>,
                                                    JpaSpecificationExecutor<SupplierCategory> {

    boolean existsByCode(String code);

    boolean existsByNameIgnoreCase(String name);

    Optional<SupplierCategory> findByCode(String code);

    Optional<SupplierCategory> findByNameIgnoreCase(String name);

    Page<SupplierCategory> findAllByIsActive(Boolean isActive, Pageable pageable);

    @Query(
            value = """
                    SELECT deleted
                    FROM supplier_categories
                    WHERE id = :id
                    """,
            nativeQuery = true
    )
    Optional<Boolean> findDeletedStatusById(@Param("id") Long id);

    @Query(
            value = """
                    SELECT EXISTS(
                        SELECT 1
                        FROM supplier_categories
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
                    UPDATE supplier_categories
                    SET deleted = FALSE,
                        deleted_at = NULL
                    WHERE id = :id
                      AND deleted = TRUE
                    """,
            nativeQuery = true
    )
    int restoreById(@Param("id") Long id);
}
