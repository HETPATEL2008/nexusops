package com.hetpatel.nexusops.supplier.repository;

import com.hetpatel.nexusops.common.persistence.AuditConfig;
import com.hetpatel.nexusops.supplier.entity.SupplierCategory;

import jakarta.persistence.EntityManager;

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
class SupplierCategoryRepositoryTest {

    @Autowired
    private SupplierCategoryRepository supplierCategoryRepository;

    @Autowired
    private EntityManager entityManager;

    private SupplierCategory createCategory(
            String name,
            String code,
            Boolean isActive
    ) {

        SupplierCategory category = new SupplierCategory();

        category.setName(name);
        category.setCode(code);
        category.setDescription("Test category description");
        category.setIsActive(isActive);

        return category;
    }

    @Test
    void save_shouldPersistCategorySuccessfully() {

        SupplierCategory savedCategory =
                supplierCategoryRepository.save(
                        createCategory(
                                "Test Electronics",
                                "TEST-ELEC",
                                true
                        )
                );

        entityManager.flush();
        entityManager.clear();

        SupplierCategory result =
                supplierCategoryRepository
                        .findById(savedCategory.getId())
                        .orElseThrow();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Electronics");
        assertThat(result.getCode()).isEqualTo("TEST-ELEC");
        assertThat(result.getDescription())
                .isEqualTo("Test category description");
        assertThat(result.getIsActive()).isTrue();
    }

    @Test
    void existsByCode_shouldReturnTrue_whenCategoryExists() {

        supplierCategoryRepository.save(
                createCategory("Test Electronics", "TEST-ELEC", true)
        );

        boolean exists =
                supplierCategoryRepository.existsByCode("TEST-ELEC");

        assertThat(exists).isTrue();
    }

    @Test
    void existsByCode_shouldReturnFalse_whenCategoryDoesNotExist() {

        boolean exists =
                supplierCategoryRepository.existsByCode("UNKNOWN");

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameIgnoreCase_shouldReturnTrue_whenCategoryExists() {

        supplierCategoryRepository.save(
                createCategory("Test Electronics", "TEST-ELEC", true)
        );

        boolean exists =
                supplierCategoryRepository
                        .existsByNameIgnoreCase("test electronics");

        assertThat(exists).isTrue();
    }

    @Test
    void existsByNameIgnoreCase_shouldReturnFalse_whenCategoryDoesNotExist() {

        boolean exists =
                supplierCategoryRepository
                        .existsByNameIgnoreCase("Unknown Category");

        assertThat(exists).isFalse();
    }

    @Test
    void findByCode_shouldReturnCategory_whenCategoryExists() {

        supplierCategoryRepository.save(
                createCategory("Test Electronics", "TEST-ELEC", true)
        );

        entityManager.flush();
        entityManager.clear();

        Optional<SupplierCategory> result =
                supplierCategoryRepository.findByCode("TEST-ELEC");

        assertThat(result).isPresent();
        assertThat(result.get().getName())
                .isEqualTo("Test Electronics");
    }

    @Test
    void findByCode_shouldReturnEmpty_whenCategoryDoesNotExist() {

        Optional<SupplierCategory> result =
                supplierCategoryRepository.findByCode("UNKNOWN");

        assertThat(result).isEmpty();
    }

    @Test
    void findByNameIgnoreCase_shouldReturnCategory_whenCategoryExists() {

        supplierCategoryRepository.save(
                createCategory("Test Electronics", "TEST-ELEC", true)
        );

        entityManager.flush();
        entityManager.clear();

        Optional<SupplierCategory> result =
                supplierCategoryRepository
                        .findByNameIgnoreCase("test electronics");

        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo("TEST-ELEC");
    }

    @Test
    void findByNameIgnoreCase_shouldReturnEmpty_whenCategoryDoesNotExist() {

        Optional<SupplierCategory> result =
                supplierCategoryRepository
                        .findByNameIgnoreCase("Unknown Category");

        assertThat(result).isEmpty();
    }

    @Test
    void findAllByIsActive_shouldReturnOnlyActiveCategories() {
        SupplierCategory activeCategory = createSupplierCategory(
                "Active Category",
                "ACTIVE-TEST",
                true
        );

        createSupplierCategory(
                "Inactive Category",
                "INACTIVE-TEST",
                false
        );

        entityManager.flush();
        entityManager.clear();

        Page<SupplierCategory> result = supplierCategoryRepository.findAllByIsActive(
                true,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .extracting(SupplierCategory::getId)
                .contains(activeCategory.getId());

        assertThat(result.getContent())
                .allMatch(category -> Boolean.TRUE.equals(category.getIsActive()));
    }

    @Test
    void findAllByIsActive_shouldReturnOnlyInactiveCategories() {

        supplierCategoryRepository.save(
                createCategory("Active Category", "ACTIVE-TEST", true)
        );

        supplierCategoryRepository.save(
                createCategory("Inactive Category", "INACTIVE-TEST", false)
        );

        entityManager.flush();
        entityManager.clear();

        Page<SupplierCategory> result =
                supplierCategoryRepository.findAllByIsActive(
                        false,
                        PageRequest.of(0, 10)
                );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getName())
                .isEqualTo("Inactive Category");
        assertThat(result.getContent().getFirst().getIsActive()).isFalse();
    }

    @Test
    void findDeletedStatusById_shouldReturnFalse_whenCategoryIsActive() {

        SupplierCategory category =
                supplierCategoryRepository.save(
                        createCategory("Test Electronics", "TEST-ELEC", true)
                );

        entityManager.flush();
        entityManager.clear();

        Optional<Boolean> result =
                supplierCategoryRepository
                        .findDeletedStatusById(category.getId());

        assertThat(result).contains(false);
    }

    @Test
    void findDeletedStatusById_shouldReturnTrue_whenCategoryIsDeleted() {

        SupplierCategory category =
                supplierCategoryRepository.save(
                        createCategory("Test Electronics", "TEST-ELEC", true)
                );

        entityManager.flush();

        supplierCategoryRepository.delete(category);

        entityManager.flush();
        entityManager.clear();

        Optional<Boolean> result =
                supplierCategoryRepository
                        .findDeletedStatusById(category.getId());

        assertThat(result).contains(true);
    }

    @Test
    void findDeletedStatusById_shouldReturnEmpty_whenCategoryDoesNotExist() {

        Optional<Boolean> result =
                supplierCategoryRepository.findDeletedStatusById(999999L);

        assertThat(result).isEmpty();
    }

    @Test
    void existsIncludingDeleted_shouldReturnOne_whenCategoryExists() {

        SupplierCategory category =
                supplierCategoryRepository.save(
                        createCategory("Test Electronics", "TEST-ELEC", true)
                );

        entityManager.flush();

        long exists =
                supplierCategoryRepository
                        .existsIncludingDeleted(category.getId());

        assertThat(exists).isEqualTo(1L);
    }

    @Test
    void existsIncludingDeleted_shouldReturnZero_whenCategoryDoesNotExist() {

        long exists =
                supplierCategoryRepository.existsIncludingDeleted(999999L);

        assertThat(exists).isZero();
    }

    @Test
    void restoreById_shouldRestoreDeletedCategory() {

        SupplierCategory category =
                supplierCategoryRepository.save(
                        createCategory("Test Electronics", "TEST-ELEC", true)
                );

        Long categoryId = category.getId();

        entityManager.flush();

        supplierCategoryRepository.delete(category);

        entityManager.flush();
        entityManager.clear();

        int restoredRows =
                supplierCategoryRepository.restoreById(categoryId);

        assertThat(restoredRows).isEqualTo(1);

        entityManager.flush();
        entityManager.clear();

        SupplierCategory restoredCategory =
                supplierCategoryRepository
                        .findById(categoryId)
                        .orElseThrow();

        assertThat(restoredCategory.getDeleted()).isFalse();
        assertThat(restoredCategory.getDeletedAt()).isNull();
    }

    @Test
    void restoreById_shouldReturnZero_whenCategoryDoesNotExist() {

        int restoredRows =
                supplierCategoryRepository.restoreById(999999L);

        assertThat(restoredRows).isZero();
    }

    @Test
    void findById_shouldNotReturnSoftDeletedCategory() {

        SupplierCategory category =
                supplierCategoryRepository.save(
                        createCategory("Test Electronics", "TEST-ELEC", true)
                );

        Long categoryId = category.getId();

        entityManager.flush();

        supplierCategoryRepository.delete(category);

        entityManager.flush();
        entityManager.clear();

        Optional<SupplierCategory> result =
                supplierCategoryRepository.findById(categoryId);

        assertThat(result).isEmpty();
    }


    private SupplierCategory createSupplierCategory(
            String name,
            String code,
            boolean isActive
    ) {
        SupplierCategory category = new SupplierCategory();
        category.setName(name);
        category.setCode(code);
        category.setDescription("Test category");
        category.setIsActive(isActive);

        return supplierCategoryRepository.save(category);
    }
}
