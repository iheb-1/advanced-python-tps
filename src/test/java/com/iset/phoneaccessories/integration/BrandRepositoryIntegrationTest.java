package com.iset.phoneaccessories.integration;

import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.repositories.BrandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Brand Repository Integration Tests")
class BrandRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BrandRepository brandRepository;

    private Brand testBrand;
    private Brand testBrand2;

    @BeforeEach
    void setUp() {
        testBrand = new Brand();
        testBrand.setName("Apple");
        testBrand.setDescription("Premium technology company");
        testBrand.setWebsiteUrl("https://www.apple.com");
        testBrand.setContactEmail("support@apple.com");

        testBrand2 = new Brand();
        testBrand2.setName("Samsung");
        testBrand2.setDescription("Global technology leader");
        testBrand2.setWebsiteUrl("https://www.samsung.com");
        testBrand2.setContactEmail("support@samsung.com");
    }

    @Test
    @DisplayName("Should save and retrieve brand by ID")
    void shouldSaveAndRetrieveBrandById() {
        // When
        Brand savedBrand = brandRepository.save(testBrand);
        entityManager.flush();
        entityManager.clear();

        Optional<Brand> foundBrand = brandRepository.findById(savedBrand.getId());

        // Then
        assertThat(foundBrand).isPresent();
        assertThat(foundBrand.get().getName()).isEqualTo("Apple");
        assertThat(foundBrand.get().getDescription()).isEqualTo("Premium technology company");
        assertThat(foundBrand.get().getWebsiteUrl()).isEqualTo("https://www.apple.com");
        assertThat(foundBrand.get().getContactEmail()).isEqualTo("support@apple.com");
    }

    @Test
    @DisplayName("Should find brand by name")
    void shouldFindBrandByName() {
        // Given
        brandRepository.save(testBrand);
        entityManager.flush();
        entityManager.clear();

        // When
        Optional<Brand> foundBrand = brandRepository.findByName("Apple");

        // Then
        assertThat(foundBrand).isPresent();
        assertThat(foundBrand.get().getName()).isEqualTo("Apple");
    }

    @Test
    @DisplayName("Should return empty when brand name not found")
    void shouldReturnEmptyWhenBrandNameNotFound() {
        // When
        Optional<Brand> foundBrand = brandRepository.findByName("NonExistent");

        // Then
        assertThat(foundBrand).isEmpty();
    }

    @Test
    @DisplayName("Should find all brands")
    void shouldFindAllBrands() {
        // Given
        brandRepository.save(testBrand);
        brandRepository.save(testBrand2);
        entityManager.flush();
        entityManager.clear();

        // When
        List<Brand> brands = brandRepository.findAll();

        // Then
        assertThat(brands).hasSize(2);
        assertThat(brands).extracting(Brand::getName)
                .containsExactlyInAnyOrder("Apple", "Samsung");
    }

    @Test
    @DisplayName("Should search brands by name containing keyword")
    void shouldSearchBrandsByNameContainingKeyword() {
        // Given
        brandRepository.save(testBrand);
        brandRepository.save(testBrand2);
        entityManager.flush();
        entityManager.clear();

        // When
        List<Brand> foundBrands = brandRepository.findByNameContainingIgnoreCase("sam");

        // Then
        assertThat(foundBrands).hasSize(1);
        assertThat(foundBrands.get(0).getName()).isEqualTo("Samsung");
    }

    @Test
    @DisplayName("Should check if brand exists by name")
    void shouldCheckIfBrandExistsByName() {
        // Given
        brandRepository.save(testBrand);
        entityManager.flush();
        entityManager.clear();

        // When & Then
        assertThat(brandRepository.existsByName("Apple")).isTrue();
        assertThat(brandRepository.existsByName("NonExistent")).isFalse();
    }

    @Test
    @DisplayName("Should update brand successfully")
    void shouldUpdateBrandSuccessfully() {
        // Given
        Brand savedBrand = brandRepository.save(testBrand);
        entityManager.flush();
        entityManager.clear();

        // When
        savedBrand.setDescription("Updated description");
        savedBrand.setWebsiteUrl("https://www.apple.com/updated");
        Brand updatedBrand = brandRepository.save(savedBrand);
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<Brand> foundBrand = brandRepository.findById(updatedBrand.getId());
        assertThat(foundBrand).isPresent();
        assertThat(foundBrand.get().getDescription()).isEqualTo("Updated description");
        assertThat(foundBrand.get().getWebsiteUrl()).isEqualTo("https://www.apple.com/updated");
    }

    @Test
    @DisplayName("Should delete brand successfully")
    void shouldDeleteBrandSuccessfully() {
        // Given
        Brand savedBrand = brandRepository.save(testBrand);
        entityManager.flush();
        entityManager.clear();

        // When
        brandRepository.deleteById(savedBrand.getId());
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<Brand> foundBrand = brandRepository.findById(savedBrand.getId());
        assertThat(foundBrand).isEmpty();
    }

    @Test
    @DisplayName("Should enforce unique name constraint")
    void shouldEnforceUniqueNameConstraint() {
        // Given
        brandRepository.save(testBrand);
        entityManager.flush();
        entityManager.clear();

        Brand duplicateBrand = new Brand();
        duplicateBrand.setName("Apple"); // Same name
        duplicateBrand.setDescription("Different description");

        // When & Then
        assertThatThrownBy(() -> {
            brandRepository.save(duplicateBrand);
            entityManager.flush();
        }).hasCauseInstanceOf(org.hibernate.exception.ConstraintViolationException.class);
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // Given
        Brand brandWithNulls = new Brand();
        brandWithNulls.setName("Test Brand");
        // Other fields are null

        // When
        Brand savedBrand = brandRepository.save(brandWithNulls);
        entityManager.flush();
        entityManager.clear();

        // Then
        Optional<Brand> foundBrand = brandRepository.findById(savedBrand.getId());
        assertThat(foundBrand).isPresent();
        assertThat(foundBrand.get().getName()).isEqualTo("Test Brand");
        assertThat(foundBrand.get().getDescription()).isNull();
        assertThat(foundBrand.get().getWebsiteUrl()).isNull();
        assertThat(foundBrand.get().getContactEmail()).isNull();
    }

    @Test
    @DisplayName("Should validate non-null name constraint")
    void shouldValidateNonNullNameConstraint() {
        // Given
        Brand brandWithoutName = new Brand();
        // name is null

        // When & Then
        assertThatThrownBy(() -> {
            brandRepository.save(brandWithoutName);
            entityManager.flush();
        }).hasCauseInstanceOf(org.hibernate.exception.ConstraintViolationException.class);
    }

    @Test
    @DisplayName("Should validate name length constraint")
    void shouldValidateNameLengthConstraint() {
        // Given
        Brand brandWithLongName = new Brand();
        brandWithLongName.setName("a".repeat(101)); // Exceeds 100 character limit

        // When & Then
        assertThatThrownBy(() -> {
            brandRepository.save(brandWithLongName);
            entityManager.flush();
        }).hasCauseInstanceOf(org.hibernate.exception.DataException.class);
    }
}
