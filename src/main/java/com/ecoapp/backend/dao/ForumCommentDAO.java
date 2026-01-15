package com.ecoapp.backend.dao;

import com.ecoapp.backend.entity.ForumComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ForumCommentDAO extends JpaRepository<ForumComment, Long> {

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

    @Query("SELECT FUNCTION('DAYOFWEEK', c.createdAt), COUNT(c) "
     + "FROM ForumComment c "
     + "WHERE c.user.userId = :userId "
     + "AND c.createdAt BETWEEN :start AND :end "
     + "GROUP BY FUNCTION('DAYOFWEEK', c.createdAt)")
    List<Object[]> countWeeklyForumComments(
        @Param("userId") Integer userId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
        );
}