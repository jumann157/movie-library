package com.moviesite.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a movie can't be found by its TMDB id, either in the Movie table
 * or in the current user's library. If it reaches a controller uncaught,
 * Spring answers with 404 Not Found.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(String message) {
        super(message);
    }
}
