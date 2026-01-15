package com.ecoapp.backend.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecoapp.backend.entity.Bookmark;

@Repository
public interface BookmarkDAO extends JpaRepository<Bookmark, Long> {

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
    // --- Filter by user ---
    List<Bookmark> findByUserUserIdOrderByCreatedAtDesc(Integer userId); // newest bookmarks first
    
    // --- Search by material keyword ---
    @Query("SELECT b FROM Bookmark b "
            + "WHERE b.user.userId = :userId "
            + "AND (LOWER(b.material.title) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "     OR LOWER(b.material.type) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "     OR LOWER(b.material.category) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "ORDER BY b.createdAt DESC")
    List<Bookmark> searchByUserIdAndKeyword(@Param("userId") Integer userId,
            @Param("keyword") String keyword);
}
