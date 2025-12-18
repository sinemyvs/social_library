package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.ActivityComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityCommentRepository extends JpaRepository<ActivityComment, Long> {
    
    @Query("SELECT ac FROM ActivityComment ac WHERE ac.activity.id = :activityId ORDER BY ac.createdAt ASC")
    List<ActivityComment> findByActivityIdOrderByCreatedAtAsc(@Param("activityId") Long activityId);
    
    @Query("SELECT COUNT(ac) FROM ActivityComment ac WHERE ac.activity.id = :activityId")
    Long countByActivityId(@Param("activityId") Long activityId);
}


