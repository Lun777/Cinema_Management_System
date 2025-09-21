package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "ratings")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "is_like", nullable = false)
    private Boolean isLike;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonBackReference(value = "user-ratings")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poster_id")
    @JsonBackReference(value = "poster-ratings")
    private Poster poster;

    public Rating() {

    }

    public Rating(Integer id, Boolean isLike) {
        this.id = id;
        this.isLike = isLike;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setLike(Boolean like) {
        isLike = like;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setPoster(Poster poster) {
        this.poster = poster;
    }

    public Integer getId() {
        return id;
    }

    public Boolean isLike() {
        return isLike;
    }

    public User getUser() {
        return user;
    }

    public Poster getPoster() {
        return poster;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "id=" + id +
                ", isLike=" + isLike +
                ", user=" + user +
                '}';
    }
}
