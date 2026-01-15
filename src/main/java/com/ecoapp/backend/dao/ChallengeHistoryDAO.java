package com.ecoapp.backend.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecoapp.backend.entity.ChallengeHistory;

@Repository
public interface ChallengeHistoryDAO extends JpaRepository<ChallengeHistory, Long> {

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
    // --- All records for a user ---
    List<ChallengeHistory> findByUserUserIdOrderByAssignedDateDesc(Integer userId);

    // Returns Object[]: [dayOfWeek, count]
    @Query("SELECT FUNCTION('DAYOFWEEK', ch.completedDate), COUNT(ch) "
            + "FROM ChallengeHistory ch "
            + "WHERE ch.user.userId = :userId "
            + "AND ch.completedDate BETWEEN :start AND :end "
            + "AND ch.status = 'completed' "
            + "GROUP BY FUNCTION('DAYOFWEEK', ch.completedDate)")
    List<Object[]> countWeeklyCompletedChallenges(@Param("userId") Integer userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    // Counts completed challenges by challenge type
    @Query("""
        SELECT COUNT(ch)
            FROM ChallengeHistory ch
            WHERE ch.user.userId = :userId
            AND LOWER(ch.status) = 'completed'
            AND LOWER(ch.challenge.challengeType) = LOWER(:type)
    """)
    int countCompletedByUserAndChallengeType(
            @Param("userId") Integer userId,
            @Param("type") String type
    );

    // --- Get a User challenge history in a community ---
    List<ChallengeHistory> findByUserUserIdAndChallengeCommunityCommunityIdOrderByAssignedDateDesc(
            Integer userId,
            Integer communityId
    );

    // --- Get histories for a challenge ---
    List<ChallengeHistory> findByChallengeChallengeId(Integer challengeId);

    // --- Check if already joined ---
    Boolean existsByUserUserIdAndChallengeChallengeId(Integer userId, Integer challengeId);

    // --- Sum progress for a challenge ---
    @Query("SELECT COALESCE(SUM(ch.progress), 0) FROM ChallengeHistory ch WHERE ch.challenge.challengeId = :challengeId")
    int sumProgressByChallengeId(@Param("challengeId") Integer challengeId);

    Integer countByChallengeChallengeId(Integer challengeId);

    List<ChallengeHistory> findByUserUserIdAndChallengeChallengeId(Integer userId, Integer challengeId);

}
