package com.iset.phoneaccessories.services;

import com.iset.phoneaccessories.entities.Accessory;
import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.entities.Category;
import com.iset.phoneaccessories.repositories.AccessoryRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AccessoryService {

    private final AccessoryRepository accessoryRepository;
    private final BrandService brandService;
    private final CategoryService categoryService;

    public AccessoryService(AccessoryRepository accessoryRepository, BrandService brandService, CategoryService categoryService) {
        this.accessoryRepository = accessoryRepository;
        this.brandService = brandService;
        this.categoryService = categoryService;
    }

    @Cacheable(value = "accessories", key = "#id")
    public Optional<Accessory> getAccessoryById(Long id) {
        return accessoryRepository.findById(id);
    }

    @Cacheable(value = "accessories")
    public Page<Accessory> getAllAccessories(Pageable pageable) {
        return accessoryRepository.findAll(pageable);
    }

    public List<Accessory> getAllAccessories() {
        return accessoryRepository.findAll();
    }

    @Cacheable(value = "accessories-by-brand", key = "#brandId")
    public List<Accessory> getAccessoriesByBrand(Long brandId) {
        return accessoryRepository.findByBrandId(brandId);
    }

    @Cacheable(value = "accessories-by-category", key = "#categoryId")
    public List<Accessory> getAccessoriesByCategory(Long categoryId) {
        return accessoryRepository.findByCategoryId(categoryId);
    }

    public List<Accessory> getAccessoriesByBrandAndCategory(Long brandId, Long categoryId) {
        return accessoryRepository.findByBrandIdAndCategoryId(brandId, categoryId);
    }

    public List<Accessory> searchAccessoriesByName(String name) {
        return accessoryRepository.findByNameContainingIgnoreCase(name);
    }

    @Cacheable(value = "low-stock-items", key = "#threshold")
    public List<Accessory> getLowStockItems(Integer threshold) {
        return accessoryRepository.findLowStockItems(threshold);
    }

    public List<Accessory> getAccessoriesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return accessoryRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public List<Accessory> getAccessoriesByType(String type) {
        return accessoryRepository.findByAccessoryType(type);
    }

    public List<Accessory> getOutOfStockItems() {
        return accessoryRepository.findOutOfStockItems();
    }

    @CachePut(value = "accessories", key = "#result.id")
    public Accessory createAccessory(Accessory accessory) {
        if (accessory.getSku() != null && accessoryRepository.existsBySku(accessory.getSku())) {
            throw new IllegalArgumentException("Accessory with SKU '" + accessory.getSku() + "' already exists");
        }

        Brand brand = brandService.getBrandById(accessory.getBrand().getId())
                .orElseThrow(() -> new RuntimeException("Brand not found with id: " + accessory.getBrand().getId()));

        Category category = categoryService.getCategoryById(accessory.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + accessory.getCategory().getId()));

        accessory.setBrand(brand);
        accessory.setCategory(category);

        return accessoryRepository.save(accessory);
    }

    @CachePut(value = "accessories", key = "#id")
    public Accessory updateAccessory(Long id, Accessory accessoryDetails) {
        return accessoryRepository.findById(id)
                .map(accessory -> {
                    if (accessoryDetails.getSku() != null && !accessory.getSku().equals(accessoryDetails.getSku()) &&
                        accessoryRepository.existsBySku(accessoryDetails.getSku())) {
                        throw new IllegalArgumentException("Accessory with SKU '" + accessoryDetails.getSku() + "' already exists");
                    }

                    accessory.setName(accessoryDetails.getName());
                    accessory.setPrice(accessoryDetails.getPrice());
                    accessory.setStock(accessoryDetails.getStock());
                    accessory.setDescription(accessoryDetails.getDescription());
                    accessory.setType(accessoryDetails.getType());
                    accessory.setColor(accessoryDetails.getColor());
                    accessory.setMaterial(accessoryDetails.getMaterial());
                    accessory.setWeightGrams(accessoryDetails.getWeightGrams());
                    accessory.setImageUrl(accessoryDetails.getImageUrl());
                    accessory.setSku(accessoryDetails.getSku());

                    if (accessoryDetails.getBrand() != null && accessoryDetails.getBrand().getId() != null) {
                        Brand brand = brandService.getBrandById(accessoryDetails.getBrand().getId())
                                .orElseThrow(() -> new RuntimeException("Brand not found with id: " + accessoryDetails.getBrand().getId()));
                        accessory.setBrand(brand);
                    }

                    if (accessoryDetails.getCategory() != null && accessoryDetails.getCategory().getId() != null) {
                        Category category = categoryService.getCategoryById(accessoryDetails.getCategory().getId())
                                .orElseThrow(() -> new RuntimeException("Category not found with id: " + accessoryDetails.getCategory().getId()));
                        accessory.setCategory(category);
                    }

                    return accessoryRepository.save(accessory);
                })
                .orElseThrow(() -> new RuntimeException("Accessory not found with id: " + id));
    }

    @CacheEvict(value = {"accessories", "accessories-by-brand", "accessories-by-category", "low-stock-items", "out-of-stock"}, allEntries = true)
    public void deleteAccessory(Long id) {
        if (accessoryRepository.existsById(id)) {
            accessoryRepository.deleteById(id);
        } else {
            throw new RuntimeException("Accessory not found with id: " + id);
        }
    }

    public boolean accessoryExists(Long id) {
        return accessoryRepository.existsById(id);
    }

    public boolean accessoryExistsBySku(String sku) {
        return accessoryRepository.existsBySku(sku);
    }

    public long countAccessoriesByBrand(Long brandId) {
        return accessoryRepository.countByBrandId(brandId);
    }

    public long countAccessoriesByCategory(Long categoryId) {
        return accessoryRepository.countByCategoryId(categoryId);
    }
}
