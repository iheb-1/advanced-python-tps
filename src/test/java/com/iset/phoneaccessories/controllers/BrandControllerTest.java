package com.iset.phoneaccessories.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.services.BrandService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BrandController.class)
@DisplayName("Brand Controller Tests")
class BrandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BrandService brandService;

    @Autowired
    private ObjectMapper objectMapper;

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
    @DisplayName("Should get all brands")
    void shouldGetAllBrands() throws Exception {
        // Given
        when(brandService.getAllBrands()).thenReturn(testBrands);

        // When & Then
        mockMvc.perform(get("/api/brands"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Apple"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Samsung"));
    }

    @Test
    @DisplayName("Should get brand by ID when it exists")
    void shouldGetBrandByIdWhenExists() throws Exception {
        // Given
        when(brandService.getBrandById(1L)).thenReturn(Optional.of(testBrand));

        // When & Then
        mockMvc.perform(get("/api/brands/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Apple"))
                .andExpect(jsonPath("$.description").value("Premium technology company"));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent brand by ID")
    void shouldReturn404WhenGettingNonExistentBrandById() throws Exception {
        // Given
        when(brandService.getBrandById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/brands/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get brand by name when it exists")
    void shouldGetBrandByNameWhenExists() throws Exception {
        // Given
        when(brandService.getBrandByName("Apple")).thenReturn(Optional.of(testBrand));

        // When & Then
        mockMvc.perform(get("/api/brands/name/Apple"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Apple"));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent brand by name")
    void shouldReturn404WhenGettingNonExistentBrandByName() throws Exception {
        // Given
        when(brandService.getBrandByName("NonExistent")).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/brands/name/NonExistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should search brands by name")
    void shouldSearchBrandsByName() throws Exception {
        // Given
        List<Brand> searchResults = Arrays.asList(testBrand);
        when(brandService.searchBrandsByName("app")).thenReturn(searchResults);

        // When & Then
        mockMvc.perform(get("/api/brands/search?name=app"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Apple"));
    }

    @Test
    @DisplayName("Should create new brand successfully")
    void shouldCreateNewBrandSuccessfully() throws Exception {
        // Given
        Brand newBrand = new Brand();
        newBrand.setName("Sony");
        newBrand.setDescription("Electronics manufacturer");

        Brand savedBrand = new Brand();
        savedBrand.setId(3L);
        savedBrand.setName("Sony");
        savedBrand.setDescription("Electronics manufacturer");

        when(brandService.createBrand(any(Brand.class))).thenReturn(savedBrand);

        // When & Then
        mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBrand)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Sony"));
    }

    @Test
    @DisplayName("Should return 422 when creating brand with existing name")
    void shouldReturn422WhenCreatingBrandWithExistingName() throws Exception {
        // Given
        Brand newBrand = new Brand();
        newBrand.setName("Apple");

        when(brandService.createBrand(any(Brand.class)))
                .thenThrow(new IllegalArgumentException("Brand with name 'Apple' already exists"));

        // When & Then
        mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBrand)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Should update existing brand successfully")
    void shouldUpdateExistingBrandSuccessfully() throws Exception {
        // Given
        Brand updateDetails = new Brand();
        updateDetails.setName("Apple Inc.");
        updateDetails.setDescription("Updated description");

        Brand updatedBrand = new Brand();
        updatedBrand.setId(1L);
        updatedBrand.setName("Apple Inc.");
        updatedBrand.setDescription("Updated description");

        when(brandService.updateBrand(eq(1L), any(Brand.class))).thenReturn(updatedBrand);

        // When & Then
        mockMvc.perform(put("/api/brands/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDetails)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Apple Inc."))
                .andExpect(jsonPath("$.description").value("Updated description"));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent brand")
    void shouldReturn404WhenUpdatingNonExistentBrand() throws Exception {
        // Given
        Brand updateDetails = new Brand();
        updateDetails.setName("Updated Name");

        when(brandService.updateBrand(eq(999L), any(Brand.class)))
                .thenThrow(new RuntimeException("Brand not found with id: 999"));

        // When & Then
        mockMvc.perform(put("/api/brands/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDetails)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 422 when updating brand with existing name")
    void shouldReturn422WhenUpdatingBrandWithExistingName() throws Exception {
        // Given
        Brand updateDetails = new Brand();
        updateDetails.setName("Samsung");

        when(brandService.updateBrand(eq(1L), any(Brand.class)))
                .thenThrow(new IllegalArgumentException("Brand with name 'Samsung' already exists"));

        // When & Then
        mockMvc.perform(put("/api/brands/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDetails)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Should delete existing brand successfully")
    void shouldDeleteExistingBrandSuccessfully() throws Exception {
        // Given
        when(brandService.brandExists(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/brands/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent brand")
    void shouldReturn404WhenDeletingNonExistentBrand() throws Exception {
        // Given
        when(brandService.brandExists(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/api/brands/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should check if brand exists")
    void shouldCheckIfBrandExists() throws Exception {
        // Given
        when(brandService.brandExists(1L)).thenReturn(true);
        when(brandService.brandExists(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/brands/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get("/api/brands/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("Should handle validation errors for invalid brand data")
    void shouldHandleValidationErrorsForInvalidBrandData() throws Exception {
        // Given
        Brand invalidBrand = new Brand();
        invalidBrand.setName(""); // Empty name should trigger validation error

        // When & Then
        mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBrand)))
                .andExpect(status().isBadRequest());
    }
}
