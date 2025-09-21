package com.example.backend.dto;

import java.time.LocalDateTime;

public class CommentDto {
    private Integer id;
    private String author;
    private String text;
    private LocalDateTime createdAt;
    private String userAvatarUrl;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getUserAvatarUrl() { return userAvatarUrl; }
    public void setUserAvatarUrl(String userAvatarUrl) { this.userAvatarUrl = userAvatarUrl; }
}
