package com.moviesite.backend.services;

import com.moviesite.backend.models.MovieResponse;
import com.moviesite.backend.models.MovieDTO;
import com.moviesite.backend.entity.Movie;
import com.moviesite.backend.exceptions.MovieNotFoundException;
import com.moviesite.backend.repository.MovieRepository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class MovieService {

    private final WebClient webClient;
    private MovieRepository movieRepo;

    @Value("${tmdb.api.key}")
    private String apiKey;

    /** Sets up the WebClient that calls the TMDB API. */
    public MovieService(MovieRepository movieRepo) {
        this.webClient = WebClient.builder()
                        .baseUrl("https://api.themoviedb.org/3/")
                        .build();
        this.movieRepo = movieRepo;
    }

    /**
     * Searches TMDB for movies whose title matches the query.
     * @param query the title (or part of it) the user typed
     * @return TMDB's first page of results
     */
    public MovieResponse searchMovies(String query) {
        return webClient.get().uri("/search/movie?api_key={apiKey}&query={query}", apiKey, query)
                        .retrieve()
                        .bodyToMono(MovieResponse.class) // turns JSON to MovieResponse object
                        .block();
    }

    /**
     * Turns a movie from the frontend/TMDB (MovieDTO) into a Movie entity that can be saved.
     * A blank release date becomes null.
     */
    private Movie convertToEntity(MovieDTO movie) {
        int movieId = movie.getId();
        String movieTitle = movie.getTitle();
        String movieOverview = movie.getOverview();
        String moviePosterPath = movie.getPoster();
        String releaseDate = movie.getReleaseDate();
        // some TMDB movies have no release date
        LocalDate movieReleaseDate = (releaseDate == null || releaseDate.isBlank()) ? null : LocalDate.parse(releaseDate);
        Movie movieRecord = new Movie(movieId, movieTitle, movieOverview, moviePosterPath, movieReleaseDate);
        return movieRecord;
    }

    /** Saves a movie (found through the TMDB search) to the Movie table. */
    public void addMovie(MovieDTO movie) { //parameter is supposed to be DTO
        Movie movieRecord = convertToEntity(movie); // turn it to movieRecord (entity)
        movieRepo.save(movieRecord); // save the entity here
    }

    /**
     * Adds the movie to the Movie table unless a movie with the same TMDB id is already there.
     * This only covers the shared Movie table; the user's own library is handled by UserMovieService.
     */
    public void checkDuplicates(MovieDTO movie) {
        int movieId = movie.getId(); //tmdb_id
        Optional<Movie> m = movieRepo.findByTmdbId(movieId); // returns movie enity
        // if movie is not in database, add it
        if(m.isEmpty()) { addMovie(movie); } 
        // add an instance to UserMovie (getUserId, and getMovieID (not tmbdID -> get primary key))
    }

    /**
     * Finds a movie in the Movie table by its TMDB id.
     * @param tmdbId the movie's TMDB id
     * @return the saved Movie
     * @throws MovieNotFoundException if no movie with that TMDB id has been saved
     */
    public Movie getMovie(int tmdbId) {
        return movieRepo.findByTmdbId(tmdbId)
                .orElseThrow(() -> new MovieNotFoundException("No movie with TMDB id " + tmdbId + " has been saved"));
    }
}
