
package com.hetpatel.nexusops.supplier.repository;

import com.hetpatel.nexusops.common.persistence.AuditConfig;

import com.hetpatel.nexusops.supplier.entity.Supplier;
import com.hetpatel.nexusops.supplier.entity.SupplierCategory;
import com.hetpatel.nexusops.supplier.entity.SupplierCategoryAssignment;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.context.annotation.Import;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(AuditConfig.class)
class SupplierCategoryAssignmentRepositoryTest {

    @Autowired
    private SupplierCategoryAssignmentRepository supplierCategoryAssignmentRepository;

    @Autowired
    private EntityManager entityManager;

    private Supplier supplier;
    private SupplierCategory category;

    private Long supplierId;
    private Long categoryId;

    @BeforeEach
    void setUp() {

        entityManager.createNativeQuery("""
                INSERT INTO suppliers (
                    legal_name,
                    supplier_code,
                    registration_status,
                    created_at,
                    created_by,
                    updated_at,
                    last_updated_by,
                    deleted
                )
                VALUES (
                    'Test Supplier',
                    'SUP-ASSIGN-001',
                    'VERIFIED',
                    CURRENT_TIMESTAMP,
                    1,
                    CURRENT_TIMESTAMP,
                    1,
                    FALSE
                )
                """).executeUpdate();

        supplierId = ((Number) entityManager.createNativeQuery("""
                SELECT id
                FROM suppliers
                WHERE supplier_code = 'SUP-ASSIGN-001'
                """).getSingleResult()).longValue();

        entityManager.createNativeQuery("""
                INSERT INTO supplier_categories (
                    name,
                    code,
                    description,
                    is_active,
                    created_at,
                    created_by,
                    updated_at,
                    last_updated_by,
                    deleted
                )
                VALUES (
                    'Test Category',
                    'CAT-ASSIGN-001',
                    'Test category description',
                    TRUE,
                    CURRENT_TIMESTAMP,
                    1,
                    CURRENT_TIMESTAMP,
                    1,
                    FALSE
                )
                """).executeUpdate();

        categoryId = ((Number) entityManager.createNativeQuery("""
                SELECT id
                FROM supplier_categories
                WHERE code = 'CAT-ASSIGN-001'
                """).getSingleResult()).longValue();

        entityManager.flush();
        entityManager.clear();

        supplier = entityManager.find(Supplier.class, supplierId);
        category = entityManager.find(SupplierCategory.class, categoryId);
    }

    private SupplierCategoryAssignment createAssignment() {

        SupplierCategoryAssignment assignment =
                new SupplierCategoryAssignment();

        assignment.setSupplier(supplier);
        assignment.setCategory(category);

        return assignment;
    }

    @Test
    void save_shouldPersistAssignmentSuccessfully() {

        SupplierCategoryAssignment savedAssignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        entityManager.flush();
        entityManager.clear();

        SupplierCategoryAssignment result =
                supplierCategoryAssignmentRepository
                        .findById(savedAssignment.getId())
                        .orElseThrow();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getSupplier().getId()).isEqualTo(supplierId);
        assertThat(result.getCategory().getId()).isEqualTo(categoryId);
    }

    @Test
    void existsByCategory_Id_shouldReturnTrue_whenAssignmentExists() {

        supplierCategoryAssignmentRepository.save(createAssignment());

        entityManager.flush();

        boolean exists =
                supplierCategoryAssignmentRepository
                        .existsByCategory_Id(categoryId);

        assertThat(exists).isTrue();
    }

    @Test
    void existsByCategory_Id_shouldReturnFalse_whenAssignmentDoesNotExist() {

        boolean exists =
                supplierCategoryAssignmentRepository
                        .existsByCategory_Id(categoryId);

        assertThat(exists).isFalse();
    }

    @Test
    void existsBySupplier_IdAndCategory_Id_shouldReturnTrue_whenAssignmentExists() {

        supplierCategoryAssignmentRepository.save(createAssignment());

        entityManager.flush();

        boolean exists =
                supplierCategoryAssignmentRepository
                        .existsBySupplier_IdAndCategory_Id(
                                supplierId,
                                categoryId
                        );

        assertThat(exists).isTrue();
    }

    @Test
    void existsBySupplier_IdAndCategory_Id_shouldReturnFalse_whenAssignmentDoesNotExist() {

        boolean exists =
                supplierCategoryAssignmentRepository
                        .existsBySupplier_IdAndCategory_Id(
                                supplierId,
                                999999L
                        );

        assertThat(exists).isFalse();
    }

    @Test
    void findBySupplier_IdAndCategory_Id_shouldReturnAssignment_whenAssignmentExists() {

        SupplierCategoryAssignment savedAssignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        entityManager.flush();
        entityManager.clear();

        Optional<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findBySupplier_IdAndCategory_Id(
                                supplierId,
                                categoryId
                        );

        assertThat(result).isPresent();
        assertThat(result.get().getId())
                .isEqualTo(savedAssignment.getId());
    }

    @Test
    void findBySupplier_IdAndCategory_Id_shouldReturnEmpty_whenAssignmentDoesNotExist() {

        Optional<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findBySupplier_IdAndCategory_Id(
                                supplierId,
                                999999L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void findAllBySupplier_Id_shouldReturnAssignmentsForSupplier() {

        supplierCategoryAssignmentRepository.save(createAssignment());

        entityManager.flush();
        entityManager.clear();

        Page<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findAllBySupplier_Id(
                                supplierId,
                                PageRequest.of(0, 10)
                        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getSupplier().getId())
                .isEqualTo(supplierId);
    }

    @Test
    void findAllBySupplier_Id_shouldReturnEmpty_whenSupplierHasNoAssignments() {

        Page<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findAllBySupplier_Id(
                                supplierId,
                                PageRequest.of(0, 10)
                        );

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findAllByCategory_Id_shouldReturnAssignmentsForCategory() {

        supplierCategoryAssignmentRepository.save(createAssignment());

        entityManager.flush();
        entityManager.clear();

        Page<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findAllByCategory_Id(
                                categoryId,
                                PageRequest.of(0, 10)
                        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getCategory().getId())
                .isEqualTo(categoryId);
    }

    @Test
    void findAllByCategory_Id_shouldReturnEmpty_whenCategoryHasNoAssignments() {

        Page<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findAllByCategory_Id(
                                categoryId,
                                PageRequest.of(0, 10)
                        );

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findDeletedStatusById_shouldReturnFalse_whenAssignmentIsActive() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        entityManager.flush();
        entityManager.clear();

        Optional<Boolean> result =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusById(assignment.getId());

        assertThat(result).contains(false);
    }

    @Test
    void findDeletedStatusById_shouldReturnTrue_whenAssignmentIsDeleted() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        entityManager.flush();

        supplierCategoryAssignmentRepository.delete(assignment);

        entityManager.flush();
        entityManager.clear();

        Optional<Boolean> result =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusById(assignment.getId());

        assertThat(result).contains(true);
    }

    @Test
    void findDeletedStatusById_shouldReturnEmpty_whenAssignmentDoesNotExist() {

        Optional<Boolean> result =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusById(999999L);

        assertThat(result).isEmpty();
    }

    @Test
    void findDeletedStatusBySupplierIdAndCategoryId_shouldReturnFalse_whenAssignmentIsActive() {

        supplierCategoryAssignmentRepository.save(createAssignment());

        entityManager.flush();
        entityManager.clear();

        Optional<Boolean> result =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusBySupplierIdAndCategoryId(
                                supplierId,
                                categoryId
                        );

        assertThat(result).contains(false);
    }

    @Test
    void findDeletedStatusBySupplierIdAndCategoryId_shouldReturnTrue_whenAssignmentIsDeleted() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        entityManager.flush();

        supplierCategoryAssignmentRepository.delete(assignment);

        entityManager.flush();
        entityManager.clear();

        Optional<Boolean> result =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusBySupplierIdAndCategoryId(
                                supplierId,
                                categoryId
                        );

        assertThat(result).contains(true);
    }

    @Test
    void findDeletedStatusBySupplierIdAndCategoryId_shouldReturnEmpty_whenAssignmentDoesNotExist() {

        Optional<Boolean> result =
                supplierCategoryAssignmentRepository
                        .findDeletedStatusBySupplierIdAndCategoryId(
                                supplierId,
                                999999L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void findDeletedAssignmentId_shouldReturnAssignmentId_whenAssignmentIsDeleted() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        Long assignmentId = assignment.getId();

        entityManager.flush();

        supplierCategoryAssignmentRepository.delete(assignment);

        entityManager.flush();
        entityManager.clear();

        Optional<Long> result =
                supplierCategoryAssignmentRepository
                        .findDeletedAssignmentId(
                                supplierId,
                                categoryId
                        );

        assertThat(result).contains(assignmentId);
    }

    @Test
    void findDeletedAssignmentId_shouldReturnEmpty_whenAssignmentIsActive() {

        supplierCategoryAssignmentRepository.save(createAssignment());

        entityManager.flush();
        entityManager.clear();

        Optional<Long> result =
                supplierCategoryAssignmentRepository
                        .findDeletedAssignmentId(
                                supplierId,
                                categoryId
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void existsIncludingDeleted_shouldReturnOne_whenAssignmentExists() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        entityManager.flush();

        long exists =
                supplierCategoryAssignmentRepository
                        .existsIncludingDeleted(assignment.getId());

        assertThat(exists).isEqualTo(1L);
    }

    @Test
    void existsIncludingDeleted_shouldReturnZero_whenAssignmentDoesNotExist() {

        long exists =
                supplierCategoryAssignmentRepository
                        .existsIncludingDeleted(999999L);

        assertThat(exists).isZero();
    }

    @Test
    void restoreById_shouldRestoreDeletedAssignment() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        Long assignmentId = assignment.getId();

        entityManager.flush();

        supplierCategoryAssignmentRepository.delete(assignment);

        entityManager.flush();
        entityManager.clear();

        int restoredRows =
                supplierCategoryAssignmentRepository
                        .restoreById(assignmentId);

        assertThat(restoredRows).isEqualTo(1);

        entityManager.flush();
        entityManager.clear();

        SupplierCategoryAssignment restoredAssignment =
                supplierCategoryAssignmentRepository
                        .findById(assignmentId)
                        .orElseThrow();

        assertThat(restoredAssignment.getDeleted()).isFalse();
        assertThat(restoredAssignment.getDeletedAt()).isNull();
    }

    @Test
    void restoreById_shouldReturnZero_whenAssignmentDoesNotExist() {

        int restoredRows =
                supplierCategoryAssignmentRepository.restoreById(999999L);

        assertThat(restoredRows).isZero();
    }

    @Test
    void findById_shouldNotReturnSoftDeletedAssignment() {

        SupplierCategoryAssignment assignment =
                supplierCategoryAssignmentRepository.save(
                        createAssignment()
                );

        Long assignmentId = assignment.getId();

        entityManager.flush();

        supplierCategoryAssignmentRepository.delete(assignment);

        entityManager.flush();
        entityManager.clear();

        Optional<SupplierCategoryAssignment> result =
                supplierCategoryAssignmentRepository
                        .findById(assignmentId);

        assertThat(result).isEmpty();
    }
}
