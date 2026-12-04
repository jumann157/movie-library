package com.moviesite.backend.models;

public class RatingRequest {
    public int rating;
    public String comment;
    
    public RatingRequest(int rating, String comment) {
        this.rating = rating;
        this.comment = comment;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }
}
