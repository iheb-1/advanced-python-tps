package com.iset.phoneaccessories.repositories;

import com.iset.phoneaccessories.entities.Brand;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {

    @Override
    @Cacheable(value = "brands", key = "#id")
    Optional<Brand> findById(Long id);

    @Override
    @Cacheable(value = "brands")
    List<Brand> findAll();

    @Cacheable(value = "brands", key = "#name")
    Optional<Brand> findByName(String name);

    @Query("SELECT b FROM Brand b WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    @Cacheable(value = "brands", key = "'search:' + #name")
    List<Brand> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Brand b WHERE b.name = :name")
    boolean existsByName(@Param("name") String name);

    @Override
    @CacheEvict(value = "brands", allEntries = true)
    <S extends Brand> S save(S entity);

    @Override
    @CacheEvict(value = "brands", allEntries = true)
    void deleteById(Long id);

    @Override
    @CacheEvict(value = "brands", allEntries = true)
    void delete(Brand entity);

    @CacheEvict(value = "brands", allEntries = true)
    void deleteAll();
}
