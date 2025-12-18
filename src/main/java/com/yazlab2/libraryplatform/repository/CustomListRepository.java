package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.CustomList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomListRepository extends JpaRepository<CustomList, Long> {
    List<CustomList> findByUserId(Long userId);
    
    @Query("SELECT cl FROM CustomList cl WHERE cl.user.id = :userId")
    List<CustomList> findByUserIdWithItems(@Param("userId") Long userId);
}






