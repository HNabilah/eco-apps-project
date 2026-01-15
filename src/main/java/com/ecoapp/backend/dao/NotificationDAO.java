package com.ecoapp.backend.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecoapp.backend.entity.Notification;

@Repository
public interface NotificationDAO extends JpaRepository<Notification, Long> {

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
    List<Notification> findByUserUserIdOrderBySentAtDesc(Integer userId);
}
