package com.moviesite.backend.models;

// Body of POST /library/{tmdbId}/rating. A rating of 0 or null clears the rating.
public class RatingRequest {
    private Integer rating;
    private String comment;

    public RatingRequest() {
        // Empty constructor for Jackson
    }

    public RatingRequest(Integer rating, String comment) {
        this.rating = rating;
        this.comment = comment;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
