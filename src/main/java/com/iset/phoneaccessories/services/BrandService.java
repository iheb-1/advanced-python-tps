package com.iset.phoneaccessories.services;

import com.iset.phoneaccessories.entities.Brand;
import com.iset.phoneaccessories.repositories.BrandRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BrandService {

    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @Cacheable(value = "brands", key = "#id")
    public Optional<Brand> getBrandById(Long id) {
        return brandRepository.findById(id);
    }

    @Cacheable(value = "brands", key = "#name")
    public Optional<Brand> getBrandByName(String name) {
        return brandRepository.findByName(name);
    }

    @Cacheable(value = "brands")
    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    public List<Brand> searchBrandsByName(String name) {
        return brandRepository.findByNameContainingIgnoreCase(name);
    }

    @CachePut(value = "brands", key = "#result.id")
    public Brand createBrand(Brand brand) {
        if (brandRepository.existsByName(brand.getName())) {
            throw new IllegalArgumentException("Brand with name '" + brand.getName() + "' already exists");
        }
        return brandRepository.save(brand);
    }

    @CachePut(value = "brands", key = "#id")
    public Brand updateBrand(Long id, Brand brandDetails) {
        return brandRepository.findById(id)
                .map(brand -> {
                    if (!brand.getName().equals(brandDetails.getName()) && 
                        brandRepository.existsByName(brandDetails.getName())) {
                        throw new IllegalArgumentException("Brand with name '" + brandDetails.getName() + "' already exists");
                    }
                    brand.setName(brandDetails.getName());
                    brand.setDescription(brandDetails.getDescription());
                    brand.setWebsiteUrl(brandDetails.getWebsiteUrl());
                    brand.setContactEmail(brandDetails.getContactEmail());
                    return brandRepository.save(brand);
                })
                .orElseThrow(() -> new RuntimeException("Brand not found with id: " + id));
    }

    @CacheEvict(value = "brands", allEntries = true)
    public void deleteBrand(Long id) {
        if (brandRepository.existsById(id)) {
            brandRepository.deleteById(id);
        } else {
            throw new RuntimeException("Brand not found with id: " + id);
        }
    }

    public boolean brandExists(Long id) {
        return brandRepository.existsById(id);
    }

    public boolean brandExistsByName(String name) {
        return brandRepository.existsByName(name);
    }
}
