package com.ecoapp.backend.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecoapp.backend.entity.Challenge;

@Repository
public interface ChallengeDAO extends JpaRepository<Challenge, Integer> {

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
    // --- Get All Challenges for a community ---
    List<Challenge> findByCommunityCommunityIdOrderByStartDateDesc(Integer communityId);

    // --- Search by title keyword ---
    List<Challenge> findByTitleContainingIgnoreCaseAndCommunityCommunityIdOrderByStartDateDesc(String keyword, Integer communityId);

    // --- Get All Active Challenges for a community ---
    List<Challenge> findByCommunityCommunityIdAndEndDateAfterOrderByStartDateDesc(Integer communityId, LocalDateTime now); 

    // --- Get All Past Challenges for a community ---
    List<Challenge> findByCommunityCommunityIdAndEndDateBeforeOrderByStartDateDesc(Integer communityId, LocalDateTime now); 

}