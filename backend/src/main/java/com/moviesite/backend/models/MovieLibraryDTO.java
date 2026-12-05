package com.moviesite.backend.models;

import java.time.LocalDate;

public class MovieLibraryDTO {
    private int tmdbId;
    private String posterPath;
    private String movieTitle;
    private String overview;
    private LocalDate releaseDate;
    private Integer rating;
    private String comment;
    private boolean watched;

    public MovieLibraryDTO(int tmdbId, String posterPath, String movieTitle, String overview, LocalDate releaseDate,
            Integer rating, String comment, boolean watched) {
        this.tmdbId = tmdbId;
        this.posterPath =  posterPath;
        this.movieTitle = movieTitle;
        this.overview = overview;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.comment = comment;
        this.watched = watched;
    }

    public int getTmdbId() {
        return tmdbId;
    }
    public void setTmdbId(int tmdbId) {
        this.tmdbId = tmdbId;
    }

    public String getPosterPath() {
        return posterPath;
    }
    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public boolean isWatched() {
        return watched;
    }
}
