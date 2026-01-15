package com.ecoapp.backend.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecoapp.backend.entity.GlobalNews;

@Repository
public interface GlobalNewsDAO extends JpaRepository<GlobalNews, Long> {

    /* 
    ==========================================================================
                    Inherited CRUD Methods from JpaRepository 
    ==========================================================================
    - CREATE:
        - <S extends T> S save(S entity)
        - <S extends T> Iterable<S> saveAll(Iterable<S> entities)

    --------------------------------------------------------------------------
    - READ:
        - Optional<T> findById(ID id)
        - Iterable<T> findAll()
        - Iterable<T> findAllById(Iterable<ID> ids)
        - long count()
        - boolean existsById(ID id)

    --------------------------------------------------------------------------
    - UPDATE:
        - <S extends T> S save(S entity)
        - <S extends T> Iterable<S> saveAll(Iterable<S> entities)
    
    --------------------------------------------------------------------------
    - DELETE:
        - void deleteById(ID id)
        - void delete(T entity)
        - void deleteAllById(Iterable<? extends ID> ids)
        - void deleteAll(Iterable<? extends T> entities)
        - void deleteAll()
    
    ==========================================================================
     */

 /* 
    ==========================================================================
                    Custom Query Methods 
    ==========================================================================
     */
    // --- Get All News for a community ---
    List<GlobalNews> findByCommunityCommunityIdOrderByPublishedAtDesc(Integer communityId);

    // --- Search by keyword ---
    @Query("SELECT l FROM GlobalNews l WHERE " +
           "LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.source) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.contentUrl) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.category) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY l.publishedAt DESC")
    List<GlobalNews> searchByKeyword(@Param("keyword") String keyword);

    // --- Get All Recent News from specified date for a community ---
    List<GlobalNews> findByCommunityCommunityIdAndPublishedAtAfterOrderByPublishedAtDesc (Integer communityId, LocalDateTime fromDate);
}
