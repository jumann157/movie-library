package com.moviesite.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.moviesite.backend.entity.User;
import com.moviesite.backend.entity.UserMovies;
import com.moviesite.backend.entity.Movie;


@Repository
public interface UserMovieRepository extends JpaRepository<UserMovies, Long>{
    /** All library entries for a user. */
    List<UserMovies> findByUser(User user);

    /** Removes a movie from a user's library. Must run inside a transaction. */
    void deleteByMovieAndUser(Movie movie, User user);

    /** True if the movie is already in the user's library. */
    boolean existsByUserAndMovie(User user, Movie movie);

    /** A user's library entry for one movie, if they have it. */
    Optional<UserMovies> findByUserAndMovie(User user, Movie movie);

}
