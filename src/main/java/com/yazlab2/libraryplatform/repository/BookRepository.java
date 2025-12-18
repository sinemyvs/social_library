package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByExternalId(String externalId);
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Book> searchByTitle(@Param("query") String query);
    
    @Query("SELECT b FROM Book b WHERE :genre MEMBER OF b.genres")
    List<Book> findByGenre(@Param("genre") String genre);
    
    @Query("SELECT b FROM Book b WHERE b.publishedYear = :year")
    List<Book> findByPublishedYear(@Param("year") Integer year);
    
    @Query("SELECT b FROM Book b WHERE b.publishedYear BETWEEN :startYear AND :endYear")
    List<Book> findByPublishedYearBetween(@Param("startYear") Integer startYear, @Param("endYear") Integer endYear);
}

