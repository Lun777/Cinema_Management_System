package com.example.backend.dto;

public class PosterListItemDto {
    private Integer posterId;
    private String posterImageUrl;
    private String movieTitle;
    private String genre;
    private String director;
    private double rating;

    public Integer getPosterId() { return posterId; }
    public void setPosterId(Integer posterId) { this.posterId = posterId; }
    public String getPosterImageUrl() { return posterImageUrl; }
    public void setPosterImageUrl(String posterImageUrl) { this.posterImageUrl = posterImageUrl; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
}
