package com.iset.phoneaccessories.services;

import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.repositories.BrandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Brand Service Tests")
class BrandServiceTest {

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandService brandService;

    private Brand testBrand;
    private List<Brand> testBrands;

    @BeforeEach
    void setUp() {
        testBrand = new Brand();
        testBrand.setId(1L);
        testBrand.setName("Apple");
        testBrand.setDescription("Premium technology company");
        testBrand.setWebsiteUrl("https://www.apple.com");
        testBrand.setContactEmail("support@apple.com");

        Brand brand2 = new Brand();
        brand2.setId(2L);
        brand2.setName("Samsung");
        brand2.setDescription("Global technology leader");

        testBrands = Arrays.asList(testBrand, brand2);
    }

    @Test
    @DisplayName("Should get brand by ID when it exists")
    void shouldGetBrandByIdWhenExists() {
        // Given
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));

        // When
        Optional<Brand> result = brandService.getBrandById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        assertThat(result.get().getName()).isEqualTo("Apple");
        verify(brandRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when brand ID does not exist")
    void shouldReturnEmptyWhenBrandIdDoesNotExist() {
        // Given
        when(brandRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Brand> result = brandService.getBrandById(999L);

        // Then
        assertThat(result).isEmpty();
        verify(brandRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get brand by name when it exists")
    void shouldGetBrandByNameWhenExists() {
        // Given
        when(brandRepository.findByName("Apple")).thenReturn(Optional.of(testBrand));

        // When
        Optional<Brand> result = brandService.getBrandByName("Apple");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Apple");
        verify(brandRepository, times(1)).findByName("Apple");
    }

    @Test
    @DisplayName("Should get all brands")
    void shouldGetAllBrands() {
        // Given
        when(brandRepository.findAll()).thenReturn(testBrands);

        // When
        List<Brand> result = brandService.getAllBrands();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Brand::getName).containsExactlyInAnyOrder("Apple", "Samsung");
        verify(brandRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should search brands by name containing keyword")
    void shouldSearchBrandsByNameContainingKeyword() {
        // Given
        List<Brand> searchResults = Arrays.asList(testBrand);
        when(brandRepository.findByNameContainingIgnoreCase("app")).thenReturn(searchResults);

        // When
        List<Brand> result = brandService.searchBrandsByName("app");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Apple");
        verify(brandRepository, times(1)).findByNameContainingIgnoreCase("app");
    }

    @Test
    @DisplayName("Should create new brand when name is unique")
    void shouldCreateNewBrandWhenNameIsUnique() {
        // Given
        Brand newBrand = new Brand();
        newBrand.setName("Sony");
        newBrand.setDescription("Electronics manufacturer");

        Brand savedBrand = new Brand();
        savedBrand.setId(3L);
        savedBrand.setName("Sony");
        savedBrand.setDescription("Electronics manufacturer");

        when(brandRepository.existsByName("Sony")).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenReturn(savedBrand);

        // When
        Brand result = brandService.createBrand(newBrand);

        // Then
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getName()).isEqualTo("Sony");
        verify(brandRepository, times(1)).existsByName("Sony");
        verify(brandRepository, times(1)).save(newBrand);
    }

    @Test
    @DisplayName("Should throw exception when creating brand with existing name")
    void shouldThrowExceptionWhenCreatingBrandWithExistingName() {
        // Given
        Brand newBrand = new Brand();
        newBrand.setName("Apple");

        when(brandRepository.existsByName("Apple")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> brandService.createBrand(newBrand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Brand with name 'Apple' already exists");
        
        verify(brandRepository, times(1)).existsByName("Apple");
        verify(brandRepository, never()).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should update existing brand")
    void shouldUpdateExistingBrand() {
        // Given
        Brand updateDetails = new Brand();
        updateDetails.setName("Apple Inc.");
        updateDetails.setDescription("Updated description");
        updateDetails.setWebsiteUrl("https://www.apple.com/new");
        updateDetails.setContactEmail("new-support@apple.com");

        Brand updatedBrand = new Brand();
        updatedBrand.setId(1L);
        updatedBrand.setName("Apple Inc.");
        updatedBrand.setDescription("Updated description");
        updatedBrand.setWebsiteUrl("https://www.apple.com/new");
        updatedBrand.setContactEmail("new-support@apple.com");

        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.existsByName("Apple Inc.")).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenReturn(updatedBrand);

        // When
        Brand result = brandService.updateBrand(1L, updateDetails);

        // Then
        assertThat(result.getName()).isEqualTo("Apple Inc.");
        assertThat(result.getDescription()).isEqualTo("Updated description");
        verify(brandRepository, times(1)).findById(1L);
        verify(brandRepository, times(1)).existsByName("Apple Inc.");
        verify(brandRepository, times(1)).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent brand")
    void shouldThrowExceptionWhenUpdatingNonExistentBrand() {
        // Given
        Brand updateDetails = new Brand();
        updateDetails.setName("Updated Name");

        when(brandRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> brandService.updateBrand(999L, updateDetails))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Brand not found with id: 999");
        
        verify(brandRepository, times(1)).findById(999L);
        verify(brandRepository, never()).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should throw exception when updating brand with existing name")
    void shouldThrowExceptionWhenUpdatingBrandWithExistingName() {
        // Given
        Brand updateDetails = new Brand();
        updateDetails.setName("Samsung");

        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.existsByName("Samsung")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> brandService.updateBrand(1L, updateDetails))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Brand with name 'Samsung' already exists");
        
        verify(brandRepository, times(1)).findById(1L);
        verify(brandRepository, times(1)).existsByName("Samsung");
        verify(brandRepository, never()).save(any(Brand.class));
    }

    @Test
    @DisplayName("Should delete existing brand")
    void shouldDeleteExistingBrand() {
        // Given
        when(brandRepository.existsById(1L)).thenReturn(true);

        // When
        brandService.deleteBrand(1L);

        // Then
        verify(brandRepository, times(1)).existsById(1L);
        verify(brandRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent brand")
    void shouldThrowExceptionWhenDeletingNonExistentBrand() {
        // Given
        when(brandRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> brandService.deleteBrand(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Brand not found with id: 999");
        
        verify(brandRepository, times(1)).existsById(999L);
        verify(brandRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should check if brand exists")
    void shouldCheckIfBrandExists() {
        // Given
        when(brandRepository.existsById(1L)).thenReturn(true);
        when(brandRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThat(brandService.brandExists(1L)).isTrue();
        assertThat(brandService.brandExists(999L)).isFalse();
        
        verify(brandRepository, times(1)).existsById(1L);
        verify(brandRepository, times(1)).existsById(999L);
    }

    @Test
    @DisplayName("Should check if brand exists by name")
    void shouldCheckIfBrandExistsByName() {
        // Given
        when(brandRepository.existsByName("Apple")).thenReturn(true);
        when(brandRepository.existsByName("NonExistent")).thenReturn(false);

        // When & Then
        assertThat(brandService.brandExistsByName("Apple")).isTrue();
        assertThat(brandService.brandExistsByName("NonExistent")).isFalse();
        
        verify(brandRepository, times(1)).existsByName("Apple");
        verify(brandRepository, times(1)).existsByName("NonExistent");
    }
}
