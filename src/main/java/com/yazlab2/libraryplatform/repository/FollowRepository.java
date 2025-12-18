package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    Optional<Follow> findByFollowerIdAndFollowedId(Long followerId, Long followedId);
    boolean existsByFollowerIdAndFollowedId(Long followerId, Long followedId);
    
    @Query("SELECT f FROM Follow f WHERE f.follower.id = :userId")
    List<Follow> findByFollowerId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(f) FROM Follow f WHERE f.follower.id = :userId")
    Long countByFollowerId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(f) FROM Follow f WHERE f.followed.id = :userId")
    Long countByFollowedId(@Param("userId") Long userId);
    
    @Query("SELECT f FROM Follow f WHERE f.followed.id = :userId ORDER BY f.createdAt DESC")
    List<Follow> findByFollowedId(@Param("userId") Long userId);
}

