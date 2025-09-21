package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "directors")
public class Director {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "director_name", nullable = false)
    private String directorName;

    @OneToMany(mappedBy = "director", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "director-movies")
    private List<Movie> movies;

    public Director() {
        movies = new ArrayList<>();
    }

    public Director(String directorName) {
        this.directorName = directorName;
        movies = new ArrayList<>();
    }

    // This constructor should only be used for testing or data migration
    // Not for regular entity creation through API
    protected Director(Integer id, String directorName) {
        this.id = id;
        this.directorName = directorName;
        movies = new ArrayList<>();
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public void setMovies(List<Movie> movies) {
        this.movies = movies;
    }

    public void addMovie(Movie movie) {
        movie.setDirector(this);
        this.movies.add(movie);
    }

    public Integer getId() {
        return id;
    }

    public String getDirectorName() {
        return directorName;
    }

    public List<Movie> getMovies() {
        return movies;
    }
}
