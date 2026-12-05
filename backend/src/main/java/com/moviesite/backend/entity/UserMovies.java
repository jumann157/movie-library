package com.moviesite.backend.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

@Entity
@Table(
    name = "User_Movies",
    // a movie can only be in a user's library once
    uniqueConstraints = @UniqueConstraint(name = "uk_user_movie", columnNames = {"user_id", "movie_id"})
)
public class UserMovies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne // Many UserMovies have One User
    @JoinColumn(
        name = "user_id",
        nullable = false
    )
    private User user;

    @ManyToOne // Many UserMovies have One Movie
    @JoinColumn(
        name = "movie_id", //primary key id, not tmdb_id
        nullable = false
    )
    private Movie movie;

    @Column(
        name = "watched",
        nullable = false,
        columnDefinition = "boolean default false"
    )
    private boolean watched;

    @Column(
        name = "rating",
        nullable = true,
        unique = false
    )
    private Integer rating; 

    @Column(
        name = "comments",
        nullable = true,
        unique = false,
        columnDefinition = "TEXT"
    )
    private String comments;

    @Column(
        name = "added_on",
        nullable = false,
        unique = false
    )
    private LocalDateTime addedOn;

    // the moods tagged on this library entry, stored in the User_Movie_Moods join table
    // (user_movie_id, mood_id) as its primary key, so a mood can't be tagged twice.
    // Hibernate deletes these rows when the entry is deleted.
    @ManyToMany
    @JoinTable(
        name = "User_Movie_Moods",
        joinColumns = @JoinColumn(name = "user_movie_id"),
        inverseJoinColumns = @JoinColumn(name = "mood_id")
    )
    private Set<Mood> moods = new HashSet<>();

    public UserMovies() {

    }

    public UserMovies(User user, Movie movie) {
        this.user = user;
        this.movie = movie;
        this.addedOn = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public boolean isWatched() {
        return watched;
    }

    public void setWatched(boolean watched) {
        this.watched = watched;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDateTime getAddedOn() {
        return addedOn;
    }

    public Set<Mood> getMoods() {
        return moods;
    }
}
