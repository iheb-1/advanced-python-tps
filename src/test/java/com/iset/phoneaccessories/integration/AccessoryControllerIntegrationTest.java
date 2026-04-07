package com.iset.phoneaccessories.integration;

import com.iset.phoneaccessories.entities.Accessory;
import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.entities.Category;
import com.iset.phoneaccessories.repositories.AccessoryRepository;
import com.iset.phoneaccessories.repositories.BrandRepository;
import com.iset.phoneaccessories.repositories.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Accessory Controller Integration Tests")
class AccessoryControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private AccessoryRepository accessoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private MockMvc mockMvc;
    private Brand testBrand;
    private Category testCategory;
    private Accessory testAccessory;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // Create test brand
        testBrand = new Brand();
        testBrand.setName("Test Brand");
        testBrand.setDescription("Test brand description");
        testBrand = brandRepository.save(testBrand);

        // Create test category
        testCategory = new Category();
        testCategory.setName("Test Category");
        testCategory.setDescription("Test category description");
        testCategory = categoryRepository.save(testCategory);

        // Create test accessory
        testAccessory = new Accessory();
        testAccessory.setName("Test Accessory");
        testAccessory.setPrice(new BigDecimal("29.99"));
        testAccessory.setStock(50);
        testAccessory.setDescription("Test accessory description");
        testAccessory.setType("Test Type");
        testAccessory.setBrand(testBrand);
        testAccessory.setCategory(testCategory);
        testAccessory = accessoryRepository.save(testAccessory);
    }

    @Test
    @DisplayName("Should get all accessories")
    void shouldGetAllAccessories() throws Exception {
        mockMvc.perform(get("/api/accessories/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Accessory"))
                .andExpect(jsonPath("$[0].price").value(29.99))
                .andExpect(jsonPath("$[0].stock").value(50));
    }

    @Test
    @DisplayName("Should get accessory by ID")
    void shouldGetAccessoryById() throws Exception {
        mockMvc.perform(get("/api/accessories/{id}", testAccessory.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(testAccessory.getId()))
                .andExpect(jsonPath("$.name").value("Test Accessory"))
                .andExpect(jsonPath("$.brand.name").value("Test Brand"))
                .andExpect(jsonPath("$.category.name").value("Test Category"));
    }

    @Test
    @DisplayName("Should return 404 for non-existent accessory ID")
    void shouldReturn404ForNonExistentAccessoryId() throws Exception {
        mockMvc.perform(get("/api/accessories/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get accessories by brand")
    void shouldGetAccessoriesByBrand() throws Exception {
        mockMvc.perform(get("/api/accessories/brand/{brandId}", testBrand.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].brand.id").value(testBrand.getId()));
    }

    @Test
    @DisplayName("Should get accessories by category")
    void shouldGetAccessoriesByCategory() throws Exception {
        mockMvc.perform(get("/api/accessories/category/{categoryId}", testCategory.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category.id").value(testCategory.getId()));
    }

    @Test
    @DisplayName("Should search accessories by name")
    void shouldSearchAccessoriesByName() throws Exception {
        mockMvc.perform(get("/api/accessories/search?name=Test"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Accessory"));
    }

    @Test
    @DisplayName("Should get low stock items")
    void shouldGetLowStockItems() throws Exception {
        // Create an accessory with low stock
        Accessory lowStockAccessory = new Accessory();
        lowStockAccessory.setName("Low Stock Accessory");
        lowStockAccessory.setPrice(new BigDecimal("10.00"));
        lowStockAccessory.setStock(5);
        lowStockAccessory.setBrand(testBrand);
        lowStockAccessory.setCategory(testCategory);
        accessoryRepository.save(lowStockAccessory);

        mockMvc.perform(get("/api/accessories/low-stock?threshold=10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].stock").value(5));
    }

    @Test
    @DisplayName("Should get accessories by price range")
    void shouldGetAccessoriesByPriceRange() throws Exception {
        mockMvc.perform(get("/api/accessories/price-range?minPrice=20.00&maxPrice=40.00"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].price").value(29.99));
    }

    @Test
    @DisplayName("Should get accessories by type")
    void shouldGetAccessoriesByType() throws Exception {
        mockMvc.perform(get("/api/accessories/type/{type}", "Test Type"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("Test Type"));
    }

    @Test
    @DisplayName("Should create new accessory")
    void shouldCreateNewAccessory() throws Exception {
        // Create another brand and category for the new accessory
        Brand newBrand = new Brand();
        newBrand.setName("New Brand");
        newBrand = brandRepository.save(newBrand);

        Category newCategory = new Category();
        newCategory.setName("New Category");
        newCategory = categoryRepository.save(newCategory);

        // Prepare new accessory data
        String newAccessoryJson = String.format("""
            {
                "name": "New Accessory",
                "price": 39.99,
                "stock": 100,
                "description": "New accessory description",
                "type": "New Type",
                "color": "Black",
                "material": "Plastic",
                "sku": "NEW-SKU-001",
                "brandId": %d,
                "categoryId": %d
            }
            """, newBrand.getId(), newCategory.getId());

        mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newAccessoryJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("New Accessory"))
                .andExpect(jsonPath("$.price").value(39.99))
                .andExpect(jsonPath("$.stock").value(100))
                .andExpect(jsonPath("$.sku").value("NEW-SKU-001"))
                .andExpect(jsonPath("$.brand.id").value(newBrand.getId()))
                .andExpect(jsonPath("$.category.id").value(newCategory.getId()));
    }

    @Test
    @DisplayName("Should return 422 when creating accessory with existing SKU")
    void shouldReturn422WhenCreatingAccessoryWithExistingSku() throws Exception {
        // Try to create accessory with same SKU as test accessory
        String duplicateSkuJson = String.format("""
            {
                "name": "Duplicate SKU Accessory",
                "price": 19.99,
                "stock": 25,
                "sku": "%s",
                "brandId": %d,
                "categoryId": %d
            }
            """, testAccessory.getSku(), testBrand.getId(), testCategory.getId());

        mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateSkuJson))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Should return 404 when creating accessory with non-existent brand")
    void shouldReturn404WhenCreatingAccessoryWithNonExistentBrand() throws Exception {
        String newAccessoryJson = String.format("""
            {
                "name": "Invalid Brand Accessory",
                "price": 29.99,
                "stock": 50,
                "brandId": 99999,
                "categoryId": %d
            }
            """, testCategory.getId());

        mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newAccessoryJson))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should update existing accessory")
    void shouldUpdateExistingAccessory() throws Exception {
        String updateJson = String.format("""
            {
                "name": "Updated Accessory",
                "price": 49.99,
                "stock": 75,
                "description": "Updated description",
                "type": "Updated Type"
            }
            """);

        mockMvc.perform(put("/api/accessories/{id}", testAccessory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Updated Accessory"))
                .andExpect(jsonPath("$.price").value(49.99))
                .andExpect(jsonPath("$.stock").value(75))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.type").value("Updated Type"));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent accessory")
    void shouldReturn404WhenUpdatingNonExistentAccessory() throws Exception {
        String updateJson = """
            {
                "name": "Updated Accessory",
                "price": 49.99,
                "stock": 75
            }
            """;

        mockMvc.perform(put("/api/accessories/{id}", 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should delete existing accessory")
    void shouldDeleteExistingAccessory() throws Exception {
        mockMvc.perform(delete("/api/accessories/{id}", testAccessory.getId()))
                .andExpect(status().isNoContent());

        // Verify accessory is deleted
        mockMvc.perform(get("/api/accessories/{id}", testAccessory.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent accessory")
    void shouldReturn404WhenDeletingNonExistentAccessory() throws Exception {
        mockMvc.perform(delete("/api/accessories/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should check if accessory exists")
    void shouldCheckIfAccessoryExists() throws Exception {
        mockMvc.perform(get("/api/accessories/{id}/exists", testAccessory.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get("/api/accessories/{id}/exists", 99999L))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("Should count accessories by brand")
    void shouldCountAccessoriesByBrand() throws Exception {
        mockMvc.perform(get("/api/accessories/brand/{brandId}/count", testBrand.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
    }

    @Test
    @DisplayName("Should count accessories by category")
    void shouldCountAccessoriesByCategory() throws Exception {
        mockMvc.perform(get("/api/accessories/category/{categoryId}/count", testCategory.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
    }
}
