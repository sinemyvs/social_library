package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.CustomListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomListItemRepository extends JpaRepository<CustomListItem, Long> {
    Optional<CustomListItem> findByCustomListIdAndBookId(Long customListId, Long bookId);
    Optional<CustomListItem> findByCustomListIdAndMovieId(Long customListId, Long movieId);
    
    List<CustomListItem> findByCustomListId(Long customListId);
    
    boolean existsByCustomListIdAndBookId(Long customListId, Long bookId);
    boolean existsByCustomListIdAndMovieId(Long customListId, Long movieId);
}






