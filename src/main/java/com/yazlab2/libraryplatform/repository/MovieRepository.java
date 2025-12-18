package com.yazlab2.libraryplatform.repository;

import com.yazlab2.libraryplatform.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    Optional<Movie> findByExternalId(String externalId);
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    @Query("SELECT m FROM Movie m WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Movie> searchByTitle(@Param("query") String query);
    
    @Query("SELECT m FROM Movie m WHERE :genre MEMBER OF m.genres")
    List<Movie> findByGenre(@Param("genre") String genre);
    
    @Query("SELECT m FROM Movie m WHERE m.releaseYear = :year")
    List<Movie> findByReleaseYear(@Param("year") Integer year);
    
    @Query("SELECT m FROM Movie m WHERE m.releaseYear BETWEEN :startYear AND :endYear")
    List<Movie> findByReleaseYearBetween(@Param("startYear") Integer startYear, @Param("endYear") Integer endYear);
}






