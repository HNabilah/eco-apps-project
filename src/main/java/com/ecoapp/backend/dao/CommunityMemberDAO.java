package com.ecoapp.backend.dao;

import java.time.LocalDateTime;

import com.ecoapp.backend.entity.CommunityMember;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommunityMemberDAO extends JpaRepository<CommunityMember, Long> {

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
    // Check if joined
    Optional<CommunityMember> findByCommunityCommunityIdAndUserUserId(
            Integer communityId, Integer userId);

    // Find all members for a community
    List<CommunityMember> findByCommunityCommunityIdOrderByJoinedAtDesc(
            Integer communityId);

    // Get all memberships for a user
    List<CommunityMember> findByUserUserId(Integer userId);

    int countByUserUserId(Integer userId);

    @Query("SELECT FUNCTION('DAYOFWEEK', cm.joinedAt), COUNT(cm) " +
           "FROM CommunityMember cm " +
           "WHERE cm.user.userId = :userId " +
           "AND cm.joinedAt BETWEEN :start AND :end " +
           "GROUP BY FUNCTION('DAYOFWEEK', cm.joinedAt)")
    List<Object[]> countWeeklyJoinedCommunities(@Param("userId") Integer userId,
                                                @Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);

}