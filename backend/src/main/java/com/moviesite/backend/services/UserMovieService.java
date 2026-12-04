package com.moviesite.backend.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moviesite.backend.entity.Movie;
import com.moviesite.backend.entity.User;
import com.moviesite.backend.entity.UserMovies;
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

    public void addUserMovie(User u, Movie m) {
        UserMovies userMovie = new UserMovies(u, m);
        userMovieRepo.save(userMovie); 
    }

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

    public List<MovieLibraryDTO> getUserLibrary(User user) {
        List<UserMovies> userMovies = userMovieRepo.findByUser(user);

        List<MovieLibraryDTO> movieLibrary = new ArrayList<>();
        for(UserMovies um : userMovies) {
            movieLibrary.add(convertToMovieLibraryDTO(um));
        }
        return movieLibrary;
    }

    public MovieLibraryDTO convertToMovieLibraryDTO(UserMovies userMovie) {
        Movie m = userMovie.getMovie();
        return new MovieLibraryDTO(
            m.getTmdbId(),
            m.getPosterPath(),
            m.getTitle(),
            m.getOverview(),
            m.getReleaseDate()
            );
    }

    @Transactional
    public void deleteUserMovie(User user, Integer tmdbId) {
        Optional<Movie> movie = movieRepo.findByTmdbId(tmdbId);
        if(movie.isPresent()) {
            userMovieRepo.deleteByMovieAndUser(movie.orElseThrow(), user);
        } else {
            System.out.println("Movie is not present");
        }
    }

    public void printAllUserMovies(User user) {
        List<MovieLibraryDTO> allMovies = getUserLibrary(user);
        for(MovieLibraryDTO movie : allMovies) {
            System.out.println(movie.getMovieTitle());
        }
    }

    @Transactional
    public void saveUserMovieRatingAndComments(User user, int tmdbId, int rating, String comment) {
        Movie movie = movieRepo.findByTmdbId(tmdbId).orElseThrow();
        UserMovies userMovie = userMovieRepo.findByUserAndMovie(user, movie).orElseThrow();
        userMovie.setRating(rating);
        userMovie.setComments(comment);
        userMovieRepo.save(userMovie);
    }
    // params -> tmdbId, rating, comments
    // get movie with corresponding tmdbId
    //usermovierepo add rating and comments by movie and by user


}