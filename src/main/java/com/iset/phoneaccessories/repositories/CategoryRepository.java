package com.iset.phoneaccessories.repositories;

import com.iset.phoneaccessories.entities.Category;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Override
    @Cacheable(value = "categories", key = "#id")
    Optional<Category> findById(Long id);

    @Override
    @Cacheable(value = "categories")
    List<Category> findAll();

    @Cacheable(value = "categories", key = "#name")
    Optional<Category> findByName(String name);

    @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    @Cacheable(value = "categories", key = "'search:' + #name")
    List<Category> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Category c WHERE c.name = :name")
    boolean existsByName(@Param("name") String name);

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    <S extends Category> S save(S entity);

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    void deleteById(Long id);

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    void delete(Category entity);

    @CacheEvict(value = "categories", allEntries = true)
    void deleteAll();
}
