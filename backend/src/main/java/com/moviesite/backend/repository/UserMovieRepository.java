package com.moviesite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.moviesite.backend.entity.User;
import com.moviesite.backend.entity.UserMovies;
import com.moviesite.backend.entity.Movie;


@Repository
public interface UserMovieRepository extends JpaRepository<UserMovies, Long>{
    List<UserMovies> findByUser(User user);
    void deleteByMovieAndUser(Movie movie, User user);
    void saveUserMovieRatingAndCommentsByMovieAndUser(Movie movie, User user, int rating, String comment);
    int findRatingByUserAndMovie(User user, Movie movie);

}
