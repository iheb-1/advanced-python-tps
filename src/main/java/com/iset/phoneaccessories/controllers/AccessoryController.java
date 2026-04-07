package com.iset.phoneaccessories.controllers;

import com.iset.phoneaccessories.entities.Accessory;
import com.iset.phoneaccessories.services.AccessoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accessories")
@Tag(name = "Accessory Management", description = "APIs for managing phone accessories")
@CrossOrigin(origins = "*")
public class AccessoryController {

    private final AccessoryService accessoryService;

    public AccessoryController(AccessoryService accessoryService) {
        this.accessoryService = accessoryService;
    }

    @GetMapping
    @Operation(summary = "Get all accessories", description = "Retrieve a paginated list of all accessories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of accessories")
    public ResponseEntity<Page<Accessory>> getAllAccessories(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<Accessory> accessories = accessoryService.getAllAccessories(pageable);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/all")
    @Operation(summary = "Get all accessories (non-paginated)", description = "Retrieve a complete list of all accessories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of accessories")
    public ResponseEntity<List<Accessory>> getAllAccessoriesList() {
        List<Accessory> accessories = accessoryService.getAllAccessories();
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get accessory by ID", description = "Retrieve a specific accessory by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved accessory"),
        @ApiResponse(responseCode = "404", description = "Accessory not found")
    })
    public ResponseEntity<Accessory> getAccessoryById(
            @Parameter(description = "Accessory ID") @PathVariable Long id) {
        return accessoryService.getAccessoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/brand/{brandId}")
    @Operation(summary = "Get accessories by brand", description = "Retrieve all accessories for a specific brand")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved accessories")
    public ResponseEntity<List<Accessory>> getAccessoriesByBrand(
            @Parameter(description = "Brand ID") @PathVariable Long brandId) {
        List<Accessory> accessories = accessoryService.getAccessoriesByBrand(brandId);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get accessories by category", description = "Retrieve all accessories for a specific category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved accessories")
    public ResponseEntity<List<Accessory>> getAccessoriesByCategory(
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        List<Accessory> accessories = accessoryService.getAccessoriesByCategory(categoryId);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/brand/{brandId}/category/{categoryId}")
    @Operation(summary = "Get accessories by brand and category", description = "Retrieve all accessories for a specific brand and category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved accessories")
    public ResponseEntity<List<Accessory>> getAccessoriesByBrandAndCategory(
            @Parameter(description = "Brand ID") @PathVariable Long brandId,
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        List<Accessory> accessories = accessoryService.getAccessoriesByBrandAndCategory(brandId, categoryId);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/search")
    @Operation(summary = "Search accessories by name", description = "Search for accessories containing the specified name")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved search results")
    public ResponseEntity<List<Accessory>> searchAccessories(
            @Parameter(description = "Search term") @RequestParam String name) {
        List<Accessory> accessories = accessoryService.searchAccessoriesByName(name);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock items", description = "Retrieve accessories with stock below the specified threshold")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved low stock items")
    public ResponseEntity<List<Accessory>> getLowStockItems(
            @Parameter(description = "Stock threshold") @RequestParam(defaultValue = "10") Integer threshold) {
        List<Accessory> accessories = accessoryService.getLowStockItems(threshold);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/price-range")
    @Operation(summary = "Get accessories by price range", description = "Retrieve accessories within the specified price range")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved accessories")
    public ResponseEntity<List<Accessory>> getAccessoriesByPriceRange(
            @Parameter(description = "Minimum price") @RequestParam BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam BigDecimal maxPrice) {
        List<Accessory> accessories = accessoryService.getAccessoriesByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get accessories by type", description = "Retrieve accessories of a specific type")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved accessories")
    public ResponseEntity<List<Accessory>> getAccessoriesByType(
            @Parameter(description = "Accessory type") @PathVariable String type) {
        List<Accessory> accessories = accessoryService.getAccessoriesByType(type);
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/out-of-stock")
    @Operation(summary = "Get out of stock items", description = "Retrieve all accessories with zero stock")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved out of stock items")
    public ResponseEntity<List<Accessory>> getOutOfStockItems() {
        List<Accessory> accessories = accessoryService.getOutOfStockItems();
        return ResponseEntity.ok(accessories);
    }

    @PostMapping
    @Operation(summary = "Create a new accessory", description = "Create a new accessory with the provided details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Accessory successfully created"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Brand or Category not found"),
        @ApiResponse(responseCode = "422", description = "Accessory with this SKU already exists")
    })
    public ResponseEntity<Accessory> createAccessory(@Valid @RequestBody Accessory accessory) {
        try {
            Accessory createdAccessory = accessoryService.createAccessory(accessory);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAccessory);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an accessory", description = "Update an existing accessory with the provided details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Accessory successfully updated"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Accessory, Brand, or Category not found"),
        @ApiResponse(responseCode = "422", description = "Accessory with this SKU already exists")
    })
    public ResponseEntity<Accessory> updateAccessory(
            @Parameter(description = "Accessory ID") @PathVariable Long id,
            @Valid @RequestBody Accessory accessoryDetails) {
        try {
            Accessory updatedAccessory = accessoryService.updateAccessory(id, accessoryDetails);
            return ResponseEntity.ok(updatedAccessory);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an accessory", description = "Delete an accessory by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Accessory successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Accessory not found")
    })
    public ResponseEntity<Void> deleteAccessory(
            @Parameter(description = "Accessory ID") @PathVariable Long id) {
        try {
            accessoryService.deleteAccessory(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Check if accessory exists", description = "Check if an accessory exists by its ID")
    @ApiResponse(responseCode = "200", description = "Existence check completed")
    public ResponseEntity<Boolean> checkAccessoryExists(
            @Parameter(description = "Accessory ID") @PathVariable Long id) {
        boolean exists = accessoryService.accessoryExists(id);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/sku/{sku}/exists")
    @Operation(summary = "Check if SKU exists", description = "Check if an accessory exists by its SKU")
    @ApiResponse(responseCode = "200", description = "Existence check completed")
    public ResponseEntity<Boolean> checkSkuExists(
            @Parameter(description = "SKU") @PathVariable String sku) {
        boolean exists = accessoryService.accessoryExistsBySku(sku);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/brand/{brandId}/count")
    @Operation(summary = "Count accessories by brand", description = "Count the number of accessories for a specific brand")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved count")
    public ResponseEntity<Long> countAccessoriesByBrand(
            @Parameter(description = "Brand ID") @PathVariable Long brandId) {
        long count = accessoryService.countAccessoriesByBrand(brandId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/category/{categoryId}/count")
    @Operation(summary = "Count accessories by category", description = "Count the number of accessories for a specific category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved count")
    public ResponseEntity<Long> countAccessoriesByCategory(
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        long count = accessoryService.countAccessoriesByCategory(categoryId);
        return ResponseEntity.ok(count);
    }
}
