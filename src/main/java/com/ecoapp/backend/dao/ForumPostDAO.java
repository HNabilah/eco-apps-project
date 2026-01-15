package com.ecoapp.backend.dao;

import com.ecoapp.backend.entity.ForumPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ForumPostDAO extends JpaRepository<ForumPost, Integer> {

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
    // --- Get all forum post for a community ---
    @Query("SELECT f FROM ForumPost f "
            + "WHERE f.community.communityId = :communityId "
            + "ORDER BY COALESCE(f.updatedAt, f.createdAt) DESC")
    List<ForumPost> findByCommunityOrderByUpdatedOrCreated(@Param("communityId") Integer communityId);

    // --- By user, order by updatedAt if exists else createdAt ---
    @Query("SELECT f FROM ForumPost f "
            + "WHERE f.user.userId = :userId "
            + "ORDER BY COALESCE(f.updatedAt, f.createdAt) DESC")
    List<ForumPost> findByUserOrderByUpdatedOrCreated(@Param("userId") Integer userId);

    @Query("SELECT FUNCTION('DAYOFWEEK', fp.createdAt), COUNT(fp) "
            + "FROM ForumPost fp "
            + "WHERE fp.user.userId = :userId "
            + "AND fp.createdAt BETWEEN :start AND :end "
            + "GROUP BY FUNCTION('DAYOFWEEK', fp.createdAt)")
    List<Object[]> countWeeklyForumPosts(
            @Param("userId") Integer userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

}
