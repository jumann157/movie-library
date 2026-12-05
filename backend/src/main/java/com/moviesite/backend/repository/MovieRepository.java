package com.moviesite.backend.repository;

import com.moviesite.backend.entity.Movie;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    /** A saved movie by its TMDB id, if it has been saved. */
    Optional<Movie> findByTmdbId(Integer tmdbId);
}
