package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String title;

    @Column(nullable = false)
    private Integer duration;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "director_id")
    @JsonBackReference(value = "director-movies")
    private Director director;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genre_id")
    @JsonBackReference
    private Genre genre;

    @OneToOne(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private Poster poster;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "movie-seances")
    private List<Seance> seances;

    public Movie() {

    }

    public Movie(Integer id, String title, Integer duration, LocalDate releaseDate) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.releaseDate = releaseDate;
        poster = new Poster();
        seances = new ArrayList<>();
    }

    public Movie(Movie movie) {
        this.id = movie.id;
        this.title = movie.title;
        this.duration = movie.duration;
        this.releaseDate = movie.releaseDate;
        this.director = movie.director;
        this.genre = movie.genre;
        this.poster = movie.poster;
        this.seances = movie.seances;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public void setDirector(Director director) {
        this.director = director;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public void setPoster(Poster poster) {
        this.poster = poster;
    }

    public void addPoster(Poster newPoster) {
        newPoster.setMovie(this);
        poster = newPoster;
    }

    public void setSeances(List<Seance> seances) {
        this.seances = seances;
    }

    public void addSeance(Seance seance) {
        seance.setMovie(this);
        seances.add(seance);
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getDuration() {
        return duration;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public Director getDirector() {
        return director;
    }

    public Genre getGenre() { return genre; }

    public Poster getPoster() {
        return poster;
    }

    public List<Seance> getSeances() {
        return seances;
    }

    @Override
    public String toString() {
        return "Movie{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", duration=" + duration +
                ", releaseDate=" + releaseDate +
                ", director='" + director + '\'' +
                ", genre=" + genre +
                ", seances=" + seances +
                '}';
    }
}
