package com.example.backend.dto;

import java.util.List;

public class PosterDetailsDto {
    private Integer posterId;
    private String posterImageUrl;
    private String movieTitle;
    private String movieDescription;
    private String genre;
    private String director;
    private double rating;
    private int likes;
    private int dislikes;
    private List<CommentDto> comments;
    private String userRating; // "like", "dislike" или null

    // Геттеры и сеттеры
    public Integer getPosterId() { return posterId; }
    public void setPosterId(Integer posterId) { this.posterId = posterId; }
    public String getPosterImageUrl() { return posterImageUrl; }
    public void setPosterImageUrl(String posterImageUrl) { this.posterImageUrl = posterImageUrl; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public String getMovieDescription() { return movieDescription; }
    public void setMovieDescription(String movieDescription) { this.movieDescription = movieDescription; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
    public int getDislikes() { return dislikes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }
    public List<CommentDto> getComments() { return comments; }
    public void setComments(List<CommentDto> comments) { this.comments = comments; }
    public String getUserRating() { return userRating; }
    public void setUserRating(String userRating) { this.userRating = userRating; }
}
