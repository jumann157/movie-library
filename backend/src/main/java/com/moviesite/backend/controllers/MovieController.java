package com.moviesite.backend.controllers;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;

import com.moviesite.backend.entity.User;
import com.moviesite.backend.models.MovieDTO;
import com.moviesite.backend.models.MovieLibraryDTO;
import com.moviesite.backend.models.MovieResponse;
import com.moviesite.backend.models.RatingRequest;
import com.moviesite.backend.models.WatchedRequest;
import com.moviesite.backend.services.MovieService;
import com.moviesite.backend.services.UserMovieService;
import com.moviesite.backend.services.UserService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@CrossOrigin(origins = "*")
public class MovieController {

    private final MovieService movieService;
    private final UserMovieService userMovieService;
    private final UserService userService;

    // for testing
    private String username = "abc123";


    public MovieController(MovieService movieService, UserMovieService userMovieService, UserService userService) {
        this.movieService = movieService;
        this.userMovieService = userMovieService;
        this.userService = userService;
    }

    // searches for movies from api
    @GetMapping("/search")
    public MovieResponse getMovieList(@RequestParam String query) {
        MovieResponse response = movieService.searchMovies(query);
        System.out.println("MOVIE RESPONSE: " + response.toString());
        return response;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addMovieToDb(@RequestBody MovieDTO movie) {
        try {
            movieService.checkDuplicates(movie); // checks if movie already exists in Movie Entity (database), if not it adds it
            // checks if movie already exists in UserMovie Entity, if not it adds it
            boolean isDuplicate = userMovieService.checkUserMovieDuplicates(userService.getUser(username), movieService.getMovie(movie.getId()));
            if(isDuplicate) {
                return ResponseEntity.status(400).body("UserMovie already exists");
            }
            return ResponseEntity.ok("Movie added successfully");
        } catch (Exception e) {
            e.printStackTrace(); 
            return ResponseEntity.status(500).body("Failed to add movie: " + e.getMessage());
        }
    }

    @GetMapping("/library")
    public List<MovieLibraryDTO> loadLibrary() {
        User user = userService.getUser(username);
        return userMovieService.getUserLibrary(user);
    }

    @DeleteMapping("/library/delete/{tmdbId}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Integer tmdbId){
        User user = userService.getUser(username);
        userMovieService.deleteUserMovie(user, tmdbId);
        return ResponseEntity.noContent().build();
    }
    
    // saves the rating (1-5, or 0 to clear) and comment for a movie in the user's library
    @PostMapping("/library/{tmdbId}/rating")
    public ResponseEntity<String> postMovieRatingAndComments(@PathVariable Integer tmdbId, @RequestBody RatingRequest request) {
        User user = userService.getUser(username);
        try {
            userMovieService.saveUserMovieRatingAndComments(user, tmdbId, request.getRating(), request.getComment());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body("Movie is not in your library");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    // marks a movie in the user's library as watched or not watched
    @PutMapping("/library/{tmdbId}/watched")
    public ResponseEntity<String> setWatched(@PathVariable Integer tmdbId, @RequestBody WatchedRequest request) {
        User user = userService.getUser(username);
        try {
            userMovieService.setWatched(user, tmdbId, request.isWatched());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body("Movie is not in your library");
        }
        return ResponseEntity.ok().build();
    }

}
