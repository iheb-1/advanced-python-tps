package com.iset.phoneaccessories.controllers;

import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.services.BrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
@Tag(name = "Brand Management", description = "APIs for managing phone accessory brands")
@CrossOrigin(origins = "*")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    @Operation(summary = "Get all brands", description = "Retrieve a list of all available brands")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of brands")
    public ResponseEntity<List<Brand>> getAllBrands() {
        List<Brand> brands = brandService.getAllBrands();
        return ResponseEntity.ok(brands);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get brand by ID", description = "Retrieve a specific brand by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved brand"),
        @ApiResponse(responseCode = "404", description = "Brand not found")
    })
    public ResponseEntity<Brand> getBrandById(
            @Parameter(description = "Brand ID") @PathVariable Long id) {
        return brandService.getBrandById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "Get brand by name", description = "Retrieve a specific brand by its name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved brand"),
        @ApiResponse(responseCode = "404", description = "Brand not found")
    })
    public ResponseEntity<Brand> getBrandByName(
            @Parameter(description = "Brand name") @PathVariable String name) {
        return brandService.getBrandByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @Operation(summary = "Search brands by name", description = "Search for brands containing the specified name")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved search results")
    public ResponseEntity<List<Brand>> searchBrands(
            @Parameter(description = "Search term") @RequestParam String name) {
        List<Brand> brands = brandService.searchBrandsByName(name);
        return ResponseEntity.ok(brands);
    }

    @PostMapping
    @Operation(summary = "Create a new brand", description = "Create a new brand with the provided details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Brand successfully created"),
        @ApiResponse(responseCode = "400", description = "Invalid input or brand already exists"),
        @ApiResponse(responseCode = "422", description = "Brand with this name already exists")
    })
    public ResponseEntity<Brand> createBrand(@Valid @RequestBody Brand brand) {
        try {
            Brand createdBrand = brandService.createBrand(brand);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBrand);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a brand", description = "Update an existing brand with the provided details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Brand successfully updated"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Brand not found"),
        @ApiResponse(responseCode = "422", description = "Brand with this name already exists")
    })
    public ResponseEntity<Brand> updateBrand(
            @Parameter(description = "Brand ID") @PathVariable Long id,
            @Valid @RequestBody Brand brandDetails) {
        try {
            Brand updatedBrand = brandService.updateBrand(id, brandDetails);
            return ResponseEntity.ok(updatedBrand);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a brand", description = "Delete a brand by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Brand successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Brand not found")
    })
    public ResponseEntity<Void> deleteBrand(
            @Parameter(description = "Brand ID") @PathVariable Long id) {
        try {
            brandService.deleteBrand(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Check if brand exists", description = "Check if a brand exists by its ID")
    @ApiResponse(responseCode = "200", description = "Existence check completed")
    public ResponseEntity<Boolean> checkBrandExists(
            @Parameter(description = "Brand ID") @PathVariable Long id) {
        boolean exists = brandService.brandExists(id);
        return ResponseEntity.ok(exists);
    }
}
