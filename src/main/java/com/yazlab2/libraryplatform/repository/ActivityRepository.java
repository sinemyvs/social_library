package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    
    @Query("SELECT a FROM Activity a " +
           "WHERE a.user.id IN :userIds " +
           "ORDER BY a.createdAt DESC")
    Page<Activity> findByUserIdsOrderByCreatedAtDesc(
        @Param("userIds") List<Long> userIds, 
        Pageable pageable
    );

    @Query("SELECT a FROM Activity a " +
           "WHERE a.user.id = :userId " +
           "ORDER BY a.createdAt DESC")
    Page<Activity> findByUserIdOrderByCreatedAtDesc(
        @Param("userId") Long userId, 
        Pageable pageable
    );
}

