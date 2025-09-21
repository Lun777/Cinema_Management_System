package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "genres")
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "genre_name", nullable = false, unique = true)
    private String genreName;

    @OneToMany(mappedBy = "genre", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Movie> movies;

    public Genre() {
        movies = new ArrayList<>();
    }

    public Genre(String genreName) {
        this.genreName = genreName;
        movies = new ArrayList<>();
    }

    // This constructor should only be used for testing or data migration
    // Not for regular entity creation through API
    protected Genre(Integer id, String genreName) {
        this.id = id;
        this.genreName = genreName;
        movies = new ArrayList<>();
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setGenreName(String genreName) {
        this.genreName = genreName;
    }

    public void setMovies(List<Movie> movies) {
        this.movies = movies;
    }

    public void addMovie(Movie movie) {
        movie.setGenre(this);
        this.movies.add(movie);
    }

    public Integer getId() {
        return id;
    }

    public String getGenreName() {
        return genreName;
    }

    public List<Movie> getMovies() {
        return movies;
    }

}
