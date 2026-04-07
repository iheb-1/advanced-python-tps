package com.iset.phoneaccessories.repositories;

import com.iset.phoneaccessories.entities.Accessory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccessoryRepository extends JpaRepository<Accessory, Long> {

    @Override
    @Cacheable(value = "accessories", key = "#id")
    Optional<Accessory> findById(Long id);

    @Override
    @Cacheable(value = "accessories")
    Page<Accessory> findAll(Pageable pageable);

    @Cacheable(value = "accessories-by-brand", key = "#brandId")
    List<Accessory> findByBrandId(Long brandId);

    @Cacheable(value = "accessories-by-category", key = "#categoryId")
    List<Accessory> findByCategoryId(Long categoryId);

    @Query("SELECT a FROM Accessory a WHERE a.brand.id = :brandId AND a.category.id = :categoryId")
    @Cacheable(value = "accessories", key = "'brand:' + #brandId + ':category:' + #categoryId")
    List<Accessory> findByBrandIdAndCategoryId(@Param("brandId") Long brandId, @Param("categoryId") Long categoryId);

    @Query("SELECT a FROM Accessory a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    @Cacheable(value = "accessories", key = "'search:' + #name")
    List<Accessory> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT a FROM Accessory a WHERE a.stock <= :threshold")
    @Cacheable(value = "low-stock-items", key = "#threshold")
    List<Accessory> findLowStockItems(@Param("threshold") Integer threshold);

    @Query("SELECT a FROM Accessory a WHERE a.price BETWEEN :minPrice AND :maxPrice")
    @Cacheable(value = "accessories", key = "'price:' + #minPrice + ':' + #maxPrice")
    List<Accessory> findByPriceBetween(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT a FROM Accessory a WHERE a.type = :type")
    @Cacheable(value = "accessories", key = "'type:' + #type")
    List<Accessory> findByAccessoryType(@Param("type") String type);

    @Query("SELECT a FROM Accessory a WHERE a.stock = 0")
    @Cacheable(value = "out-of-stock")
    List<Accessory> findOutOfStockItems();

    @Query("SELECT COUNT(a) FROM Accessory a WHERE a.brand.id = :brandId")
    long countByBrandId(@Param("brandId") Long brandId);

    @Query("SELECT COUNT(a) FROM Accessory a WHERE a.category.id = :categoryId")
    long countByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Accessory a WHERE a.sku = :sku")
    boolean existsBySku(@Param("sku") String sku);

    @Override
    @CacheEvict(value = {"accessories", "accessories-by-brand", "accessories-by-category", "low-stock-items", "out-of-stock"}, allEntries = true)
    <S extends Accessory> S save(S entity);

    @Override
    @CacheEvict(value = {"accessories", "accessories-by-brand", "accessories-by-category", "low-stock-items", "out-of-stock"}, allEntries = true)
    void deleteById(Long id);

    @Override
    @CacheEvict(value = {"accessories", "accessories-by-brand", "accessories-by-category", "low-stock-items", "out-of-stock"}, allEntries = true)
    void delete(Accessory entity);

    @CacheEvict(value = {"accessories", "accessories-by-brand", "accessories-by-category", "low-stock-items", "out-of-stock"}, allEntries = true)
    void deleteAll();
}
