package com.example.backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "body", nullable = false)
    private String body;

    @Column(name = "creation_time")
    private LocalDateTime creationTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonBackReference(value = "user-comments")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poster_id")
    @JsonBackReference(value = "poster-comments")
    private Poster poster;

    public Comment() {

    }

    public Comment(Integer id, String body) {
        this.id = id;
        this.body = body;
        creationTime = LocalDateTime.now();
    }

    public Comment(Integer id, String body, LocalDateTime creationTime) {
        this.id = id;
        this.body = body;
        this.creationTime = creationTime;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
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

    public String getBody() {
        return body;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public User getUser() {
        return user;
    }

    public Poster getPoster() {
        return poster;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", body='" + body + '\'' +
                ", creationTime=" + creationTime +
                ", user=" + user +
                '}';
    }
}
