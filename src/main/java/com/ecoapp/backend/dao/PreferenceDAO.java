package com.ecoapp.backend.dao;

import com.ecoapp.backend.entity.Preference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

import java.util.List;

@Repository
public interface PreferenceDAO extends JpaRepository<Preference, Long> {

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
    // --- Check if the preference exist ---
    boolean existsByUserUserIdAndCategory(Integer userId, String category);

    // --- Get All Preferences for a user ---
    List<Preference> findByUserUserId(Integer userId);

    // --- Get specific preference by user & category ---
    Optional<Preference> findByUserUserIdAndCategory(Integer userId, String category);

}
