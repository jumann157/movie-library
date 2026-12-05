package com.moviesite.backend.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moviesite.backend.entity.Movie;
import com.moviesite.backend.entity.User;
import com.moviesite.backend.entity.UserMovies;
import com.moviesite.backend.exceptions.MovieNotFoundException;
import com.moviesite.backend.models.MovieLibraryDTO;
import com.moviesite.backend.repository.MovieRepository;
import com.moviesite.backend.repository.UserMovieRepository;

@Service
public class UserMovieService {
    private UserMovieRepository userMovieRepo;
    private MovieRepository movieRepo;

    public UserMovieService(UserMovieRepository userMovieRepo, MovieRepository movieRepo) {
        this.userMovieRepo = userMovieRepo;
        this.movieRepo = movieRepo;
    }

    /** Adds a movie to a user's library (a new User_Movies row). */
    public void addUserMovie(User u, Movie m) {
        UserMovies userMovie = new UserMovies(u, m);
        userMovieRepo.save(userMovie); 
    }

    /**
     * Adds the movie to the user's library if it isn't there yet.
     * @return true if the user already had the movie (nothing added), false if it was just added
     */
    public boolean checkUserMovieDuplicates(User u, Movie m) {
        List<UserMovies> movies = userMovieRepo.findByUser(u); 
        for (UserMovies umv : movies) {
            System.out.println(umv.getMovie().getTitle());

            Movie userMovie = umv.getMovie();
            if(userMovie.equals(m)) {
                return true; // duplicate is found, user already has movie added to their library
            }
        }
        addUserMovie(u, m); // if not found (movie is NOT added to user's library), add a record
        return false; // m is not found
    }

    /** Returns every movie in the user's library, with their rating, comment and watched state. */
    public List<MovieLibraryDTO> getUserLibrary(User user) {
        List<UserMovies> userMovies = userMovieRepo.findByUser(user);

        List<MovieLibraryDTO> movieLibrary = new ArrayList<>();
        for(UserMovies um : userMovies) {
            movieLibrary.add(convertToMovieLibraryDTO(um));
        }
        return movieLibrary;
    }

    /** Combines a library entry and its movie into the object sent to the frontend. */
    public MovieLibraryDTO convertToMovieLibraryDTO(UserMovies userMovie) {
        Movie m = userMovie.getMovie();
        return new MovieLibraryDTO(
            m.getTmdbId(),
            m.getPosterPath(),
            m.getTitle(),
            m.getOverview(),
            m.getReleaseDate(),
            userMovie.getRating(),
            userMovie.getComments(),
            userMovie.isWatched()
            );
    }

    /**
     * Removes a movie from the user's library. The movie stays in the shared Movie table.
     * Does nothing if no movie with that TMDB id has been saved.
     */
    @Transactional
    public void deleteUserMovie(User user, Integer tmdbId) {
        Optional<Movie> movie = movieRepo.findByTmdbId(tmdbId);
        if(movie.isPresent()) {
            userMovieRepo.deleteByMovieAndUser(movie.orElseThrow(), user);
        } else {
            System.out.println("Movie is not present");
        }
    }

    /** Prints the titles in the user's library to the console (for debugging). */
    public void printAllUserMovies(User user) {
        List<MovieLibraryDTO> allMovies = getUserLibrary(user);
        for(MovieLibraryDTO movie : allMovies) {
            System.out.println(movie.getMovieTitle());
        }
    }

    /**
     * Saves the user's rating and comment for a movie in their library.
     * @param rating 1 to 5; 0 or null clears the rating
     * @param comment blank clears the comment
     * @throws IllegalArgumentException if the rating isn't between 0 and 5
     * @throws MovieNotFoundException if the movie isn't in the user's library
     */
    @Transactional
    public void saveUserMovieRatingAndComments(User user, int tmdbId, Integer rating, String comment) {
        if (rating != null && (rating < 0 || rating > 5)) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        UserMovies userMovie = getUserMovie(user, tmdbId);
        userMovie.setRating(rating == null || rating == 0 ? null : rating); // 0 means "no rating"
        userMovie.setComments(comment == null || comment.isBlank() ? null : comment);
        userMovieRepo.save(userMovie);
    }

    /**
     * Marks a movie in the user's library as watched or not watched.
     * @throws MovieNotFoundException if the movie isn't in the user's library
     */
    @Transactional
    public void setWatched(User user, int tmdbId, boolean watched) {
        UserMovies userMovie = getUserMovie(user, tmdbId);
        userMovie.setWatched(watched);
        userMovieRepo.save(userMovie);
    }

    /**
     * Finds the user's library entry for a movie.
     * @throws MovieNotFoundException if the movie was never saved or isn't in the user's library
     */
    private UserMovies getUserMovie(User user, int tmdbId) {
        Movie movie = movieRepo.findByTmdbId(tmdbId)
                .orElseThrow(() -> new MovieNotFoundException("No movie with TMDB id " + tmdbId + " has been saved"));
        return userMovieRepo.findByUserAndMovie(user, movie)
                .orElseThrow(() -> new MovieNotFoundException("Movie " + tmdbId + " is not in your library"));
    }


}