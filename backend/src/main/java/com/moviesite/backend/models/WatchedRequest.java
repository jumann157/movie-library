package com.moviesite.backend.models;

// Body of PUT /library/{tmdbId}/watched
public class WatchedRequest {
    private boolean watched;

    public WatchedRequest() {
        // Empty constructor for Jackson
    }

    public boolean isWatched() {
        return watched;
    }

    public void setWatched(boolean watched) {
        this.watched = watched;
    }
}
