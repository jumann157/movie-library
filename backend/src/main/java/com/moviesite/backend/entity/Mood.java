package com.moviesite.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Mood")
public class Mood {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "name",
        nullable = false,
        unique = true
    )
    private String name;

    public Mood() {

    }

    public Mood(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // two moods are the same if they have the same name (name is unique), so a Set never holds one twice
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mood other)) return false;
        return name != null && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name == null ? 0 : name.hashCode();
    }
}
