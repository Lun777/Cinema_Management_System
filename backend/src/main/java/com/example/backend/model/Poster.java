package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posters")
public class Poster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "poster_URL")
    private String posterURL;

    @Column(name = "description")
    private String description;

    private Integer likes = 0;

    private Integer dislikes = 0;

    @OneToOne
    @JoinColumn(name = "movie_id")
    @JsonBackReference
    private Movie movie;

    @OneToMany(mappedBy = "poster", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "poster-ratings")
    private List<Rating> ratings;

    @OneToMany(mappedBy = "poster", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "poster-comments")
    private List<Comment> comments;

    public Poster() {
        this.likes = 0;
        this.dislikes = 0;
        this.ratings = new ArrayList<>();
        this.comments = new ArrayList<>();
    }

    public Poster(String posterURL, String description) {
        this.posterURL = posterURL;
        this.description = description;
        this.likes = 0;
        this.dislikes = 0;
        this.ratings = new ArrayList<>();
        this.comments = new ArrayList<>();
    }

    public Poster(Poster poster) {
        this.posterURL = poster.posterURL;
        this.description = poster.description;
        this.likes = poster.likes;
        this.dislikes = poster.dislikes;
        if (poster.movie != null) {
            this.movie = new Movie(poster.movie);
        }
        this.ratings = poster.ratings;
        this.comments = poster.comments;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setPosterURL(String posterURL) {
        this.posterURL = posterURL;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public void setDislikes(Integer dislikes) {
        this.dislikes = dislikes;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public void addRating(Rating rating) {
        rating.setPoster(this);
        ratings.add(rating);
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public void addComment(Comment comment) {
        comment.setPoster(this);
        comments.add(comment);
    }

    public Integer getId() {
        return id;
    }

    public String getPosterURL() {
        return posterURL;
    }

    public String getDescription() {
        return description;
    }

    public Integer getLikes() {
        return likes;
    }

    public Integer getDislikes() {
        return dislikes;
    }

    public int getDiff() {
        return likes - dislikes;
    }

    public Movie getMovie() {
        return movie;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

    public List<Comment> getComments() {
        return comments;
    }

    @Override
    public String toString() {
        return "Poster{" +
                "id=" + id +
                ", posterURL='" + posterURL + '\'' +
                ", description='" + description + '\'' +
                ", likes=" + likes +
                ", dislikes=" + dislikes +
                ", movie=" + movie +
                ", ratings=" + ratings +
                ", comments=" + comments +
                '}';
    }
}
