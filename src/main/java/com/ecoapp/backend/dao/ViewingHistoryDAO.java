package com.ecoapp.backend.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecoapp.backend.entity.ViewingHistory;

@Repository
public interface ViewingHistoryDAO extends JpaRepository<ViewingHistory, Long> {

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

    // Find user viewing history based on type
    List<ViewingHistory> findByUserUserIdAndItemTypeOrderByViewedAt(Integer userId, String itemType);

    // Check if user viewed the item
    Optional<ViewingHistory> findByUserUserIdAndItemTypeAndItemId(Integer userId, String itemType, Long itemId);

    // Count views for one learning material
    long countByItemId(Long itemId); 

    // Returns Object[]: [dayOfWeek, itemType, count]
    @Query("SELECT FUNCTION('DAYOFWEEK', v.viewedAt) AS dayOfWeek, v.itemType, COUNT(v) " +
           "FROM ViewingHistory v " +
           "WHERE v.user.userId = :userId AND v.viewedAt BETWEEN :start AND :end " +
           "GROUP BY FUNCTION('DAYOFWEEK', v.viewedAt), v.itemType")
    List<Object[]> countWeeklyViewsWithType(@Param("userId") Integer userId,
                                            @Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);


}
