package com.iset.phoneaccessories.services;

import com.iset.phoneaccessories.entities.Accessory;
import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.entities.Category;
import com.iset.phoneaccessories.repositories.AccessoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Accessory Service Tests")
class AccessoryServiceTest {

    @Mock
    private AccessoryRepository accessoryRepository;

    @Mock
    private BrandService brandService;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private AccessoryService accessoryService;

    private Brand testBrand;
    private Category testCategory;
    private Accessory testAccessory;
    private List<Accessory> testAccessories;

    @BeforeEach
    void setUp() {
        testBrand = new Brand();
        testBrand.setId(1L);
        testBrand.setName("Apple");

        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("Chargers & Cables");

        testAccessory = new Accessory();
        testAccessory.setId(1L);
        testAccessory.setName("iPhone Charger");
        testAccessory.setPrice(new BigDecimal("29.99"));
        testAccessory.setStock(50);
        testAccessory.setDescription("Original iPhone charger");
        testAccessory.setType("Wall Charger");
        testAccessory.setBrand(testBrand);
        testAccessory.setCategory(testCategory);

        Accessory accessory2 = new Accessory();
        accessory2.setId(2L);
        accessory2.setName("Samsung Cable");
        accessory2.setPrice(new BigDecimal("19.99"));
        accessory2.setStock(30);
        accessory2.setBrand(testBrand);
        accessory2.setCategory(testCategory);

        testAccessories = Arrays.asList(testAccessory, accessory2);
    }

    @Test
    @DisplayName("Should get accessory by ID when it exists")
    void shouldGetAccessoryByIdWhenExists() {
        // Given
        when(accessoryRepository.findById(1L)).thenReturn(Optional.of(testAccessory));

        // When
        Optional<Accessory> result = accessoryService.getAccessoryById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        assertThat(result.get().getName()).isEqualTo("iPhone Charger");
        verify(accessoryRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when accessory ID does not exist")
    void shouldReturnEmptyWhenAccessoryIdDoesNotExist() {
        // Given
        when(accessoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Accessory> result = accessoryService.getAccessoryById(999L);

        // Then
        assertThat(result).isEmpty();
        verify(accessoryRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get paginated accessories")
    void shouldGetPaginatedAccessories() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Accessory> accessoryPage = new PageImpl<>(testAccessories);
        when(accessoryRepository.findAll(pageable)).thenReturn(accessoryPage);

        // When
        Page<Accessory> result = accessoryService.getAllAccessories(pageable);

        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(accessoryRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should get all accessories as list")
    void shouldGetAllAccessoriesAsList() {
        // Given
        when(accessoryRepository.findAll()).thenReturn(testAccessories);

        // When
        List<Accessory> result = accessoryService.getAllAccessories();

        // Then
        assertThat(result).hasSize(2);
        verify(accessoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get accessories by brand ID")
    void shouldGetAccessoriesByBrandId() {
        // Given
        when(accessoryRepository.findByBrandId(1L)).thenReturn(testAccessories);

        // When
        List<Accessory> result = accessoryService.getAccessoriesByBrand(1L);

        // Then
        assertThat(result).hasSize(2);
        verify(accessoryRepository, times(1)).findByBrandId(1L);
    }

    @Test
    @DisplayName("Should get accessories by category ID")
    void shouldGetAccessoriesByCategoryId() {
        // Given
        when(accessoryRepository.findByCategoryId(1L)).thenReturn(testAccessories);

        // When
        List<Accessory> result = accessoryService.getAccessoriesByCategory(1L);

        // Then
        assertThat(result).hasSize(2);
        verify(accessoryRepository, times(1)).findByCategoryId(1L);
    }

    @Test
    @DisplayName("Should get accessories by brand and category")
    void shouldGetAccessoriesByBrandAndCategory() {
        // Given
        when(accessoryRepository.findByBrandIdAndCategoryId(1L, 1L)).thenReturn(testAccessories);

        // When
        List<Accessory> result = accessoryService.getAccessoriesByBrandAndCategory(1L, 1L);

        // Then
        assertThat(result).hasSize(2);
        verify(accessoryRepository, times(1)).findByBrandIdAndCategoryId(1L, 1L);
    }

    @Test
    @DisplayName("Should search accessories by name")
    void shouldSearchAccessoriesByName() {
        // Given
        List<Accessory> searchResults = Arrays.asList(testAccessory);
        when(accessoryRepository.findByNameContainingIgnoreCase("iPhone")).thenReturn(searchResults);

        // When
        List<Accessory> result = accessoryService.searchAccessoriesByName("iPhone");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("iPhone Charger");
        verify(accessoryRepository, times(1)).findByNameContainingIgnoreCase("iPhone");
    }

    @Test
    @DisplayName("Should get low stock items")
    void shouldGetLowStockItems() {
        // Given
        Accessory lowStockAccessory = new Accessory();
        lowStockAccessory.setId(3L);
        lowStockAccessory.setName("Low Stock Item");
        lowStockAccessory.setStock(5);
        
        List<Accessory> lowStockItems = Arrays.asList(lowStockAccessory);
        when(accessoryRepository.findLowStockItems(10)).thenReturn(lowStockItems);

        // When
        List<Accessory> result = accessoryService.getLowStockItems(10);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStock()).isEqualTo(5);
        verify(accessoryRepository, times(1)).findLowStockItems(10);
    }

    @Test
    @DisplayName("Should get accessories by price range")
    void shouldGetAccessoriesByPriceRange() {
        // Given
        BigDecimal minPrice = new BigDecimal("10.00");
        BigDecimal maxPrice = new BigDecimal("30.00");
        when(accessoryRepository.findByPriceBetween(minPrice, maxPrice)).thenReturn(testAccessories);

        // When
        List<Accessory> result = accessoryService.getAccessoriesByPriceRange(minPrice, maxPrice);

        // Then
        assertThat(result).hasSize(2);
        verify(accessoryRepository, times(1)).findByPriceBetween(minPrice, maxPrice);
    }

    @Test
    @DisplayName("Should get accessories by type")
    void shouldGetAccessoriesByType() {
        // Given
        when(accessoryRepository.findByAccessoryType("Wall Charger")).thenReturn(testAccessories);

        // When
        List<Accessory> result = accessoryService.getAccessoriesByType("Wall Charger");

        // Then
        assertThat(result).hasSize(2);
        verify(accessoryRepository, times(1)).findByAccessoryType("Wall Charger");
    }

    @Test
    @DisplayName("Should get out of stock items")
    void shouldGetOutOfStockItems() {
        // Given
        Accessory outOfStockAccessory = new Accessory();
        outOfStockAccessory.setId(4L);
        outOfStockAccessory.setName("Out of Stock Item");
        outOfStockAccessory.setStock(0);
        
        List<Accessory> outOfStockItems = Arrays.asList(outOfStockAccessory);
        when(accessoryRepository.findOutOfStockItems()).thenReturn(outOfStockItems);

        // When
        List<Accessory> result = accessoryService.getOutOfStockItems();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStock()).isEqualTo(0);
        verify(accessoryRepository, times(1)).findOutOfStockItems();
    }

    @Test
    @DisplayName("Should create new accessory successfully")
    void shouldCreateNewAccessorySuccessfully() {
        // Given
        Accessory newAccessory = new Accessory();
        newAccessory.setName("New Accessory");
        newAccessory.setPrice(new BigDecimal("25.99"));
        newAccessory.setStock(100);
        newAccessory.setBrand(testBrand);
        newAccessory.setCategory(testCategory);

        Accessory savedAccessory = new Accessory();
        savedAccessory.setId(5L);
        savedAccessory.setName("New Accessory");
        savedAccessory.setPrice(new BigDecimal("25.99"));
        savedAccessory.setStock(100);
        savedAccessory.setBrand(testBrand);
        savedAccessory.setCategory(testCategory);

        when(brandService.getBrandById(1L)).thenReturn(Optional.of(testBrand));
        when(categoryService.getCategoryById(1L)).thenReturn(Optional.of(testCategory));
        when(accessoryRepository.existsBySku(anyString())).thenReturn(false);
        when(accessoryRepository.save(any(Accessory.class))).thenReturn(savedAccessory);

        // When
        Accessory result = accessoryService.createAccessory(newAccessory);

        // Then
        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getName()).isEqualTo("New Accessory");
        verify(brandService, times(1)).getBrandById(1L);
        verify(categoryService, times(1)).getCategoryById(1L);
        verify(accessoryRepository, times(1)).save(any(Accessory.class));
    }

    @Test
    @DisplayName("Should throw exception when creating accessory with non-existent brand")
    void shouldThrowExceptionWhenCreatingAccessoryWithNonExistentBrand() {
        // Given
        Accessory newAccessory = new Accessory();
        newAccessory.setName("New Accessory");
        newAccessory.setBrand(testBrand);
        newAccessory.setCategory(testCategory);

        when(brandService.getBrandById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> accessoryService.createAccessory(newAccessory))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Brand not found with id: 1");
        
        verify(brandService, times(1)).getBrandById(1L);
        verify(accessoryRepository, never()).save(any(Accessory.class));
    }

    @Test
    @DisplayName("Should throw exception when creating accessory with existing SKU")
    void shouldThrowExceptionWhenCreatingAccessoryWithExistingSku() {
        // Given
        Accessory newAccessory = new Accessory();
        newAccessory.setName("New Accessory");
        newAccessory.setSku("EXISTING-SKU");
        newAccessory.setBrand(testBrand);
        newAccessory.setCategory(testCategory);

        when(brandService.getBrandById(1L)).thenReturn(Optional.of(testBrand));
        when(categoryService.getCategoryById(1L)).thenReturn(Optional.of(testCategory));
        when(accessoryRepository.existsBySku("EXISTING-SKU")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> accessoryService.createAccessory(newAccessory))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Accessory with SKU 'EXISTING-SKU' already exists");
        
        verify(accessoryRepository, times(1)).existsBySku("EXISTING-SKU");
        verify(accessoryRepository, never()).save(any(Accessory.class));
    }

    @Test
    @DisplayName("Should update existing accessory successfully")
    void shouldUpdateExistingAccessorySuccessfully() {
        // Given
        Accessory updateDetails = new Accessory();
        updateDetails.setName("Updated Accessory");
        updateDetails.setPrice(new BigDecimal("35.99"));
        updateDetails.setStock(75);

        Accessory updatedAccessory = new Accessory();
        updatedAccessory.setId(1L);
        updatedAccessory.setName("Updated Accessory");
        updatedAccessory.setPrice(new BigDecimal("35.99"));
        updatedAccessory.setStock(75);
        updatedAccessory.setBrand(testBrand);
        updatedAccessory.setCategory(testCategory);

        when(accessoryRepository.findById(1L)).thenReturn(Optional.of(testAccessory));
        when(accessoryRepository.existsBySku(anyString())).thenReturn(false);
        when(accessoryRepository.save(any(Accessory.class))).thenReturn(updatedAccessory);

        // When
        Accessory result = accessoryService.updateAccessory(1L, updateDetails);

        // Then
        assertThat(result.getName()).isEqualTo("Updated Accessory");
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("35.99"));
        assertThat(result.getStock()).isEqualTo(75);
        verify(accessoryRepository, times(1)).findById(1L);
        verify(accessoryRepository, times(1)).save(any(Accessory.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent accessory")
    void shouldThrowExceptionWhenUpdatingNonExistentAccessory() {
        // Given
        Accessory updateDetails = new Accessory();
        updateDetails.setName("Updated Accessory");

        when(accessoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> accessoryService.updateAccessory(999L, updateDetails))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Accessory not found with id: 999");
        
        verify(accessoryRepository, times(1)).findById(999L);
        verify(accessoryRepository, never()).save(any(Accessory.class));
    }

    @Test
    @DisplayName("Should delete existing accessory")
    void shouldDeleteExistingAccessory() {
        // Given
        when(accessoryRepository.existsById(1L)).thenReturn(true);

        // When
        accessoryService.deleteAccessory(1L);

        // Then
        verify(accessoryRepository, times(1)).existsById(1L);
        verify(accessoryRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent accessory")
    void shouldThrowExceptionWhenDeletingNonExistentAccessory() {
        // Given
        when(accessoryRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> accessoryService.deleteAccessory(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Accessory not found with id: 999");
        
        verify(accessoryRepository, times(1)).existsById(999L);
        verify(accessoryRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should check if accessory exists")
    void shouldCheckIfAccessoryExists() {
        // Given
        when(accessoryRepository.existsById(1L)).thenReturn(true);
        when(accessoryRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThat(accessoryService.accessoryExists(1L)).isTrue();
        assertThat(accessoryService.accessoryExists(999L)).isFalse();
        
        verify(accessoryRepository, times(1)).existsById(1L);
        verify(accessoryRepository, times(1)).existsById(999L);
    }

    @Test
    @DisplayName("Should check if accessory exists by SKU")
    void shouldCheckIfAccessoryExistsBySku() {
        // Given
        when(accessoryRepository.existsBySku("EXISTING-SKU")).thenReturn(true);
        when(accessoryRepository.existsBySku("NON-EXISTENT-SKU")).thenReturn(false);

        // When & Then
        assertThat(accessoryService.accessoryExistsBySku("EXISTING-SKU")).isTrue();
        assertThat(accessoryService.accessoryExistsBySku("NON-EXISTENT-SKU")).isFalse();
        
        verify(accessoryRepository, times(1)).existsBySku("EXISTING-SKU");
        verify(accessoryRepository, times(1)).existsBySku("NON-EXISTENT-SKU");
    }

    @Test
    @DisplayName("Should count accessories by brand")
    void shouldCountAccessoriesByBrand() {
        // Given
        when(accessoryRepository.countByBrandId(1L)).thenReturn(5L);

        // When
        Long result = accessoryService.countAccessoriesByBrand(1L);

        // Then
        assertThat(result).isEqualTo(5L);
        verify(accessoryRepository, times(1)).countByBrandId(1L);
    }

    @Test
    @DisplayName("Should count accessories by category")
    void shouldCountAccessoriesByCategory() {
        // Given
        when(accessoryRepository.countByCategoryId(1L)).thenReturn(3L);

        // When
        Long result = accessoryService.countAccessoriesByCategory(1L);

        // Then
        assertThat(result).isEqualTo(3L);
        verify(accessoryRepository, times(1)).countByCategoryId(1L);
    }
}
