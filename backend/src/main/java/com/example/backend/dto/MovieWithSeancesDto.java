package com.example.backend.dto;

import java.util.List;

public class MovieWithSeancesDto {
    private Integer id;
    private String title;
    private String description;
    private String posterUrl;
    private List<GenreDto> genres;
    private List<SeanceDto> seances;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public List<GenreDto> getGenres() {
        return genres;
    }

    public void setGenres(List<GenreDto> genres) {
        this.genres = genres;
    }

    public List<SeanceDto> getSeances() {
        return seances;
    }

    public void setSeances(List<SeanceDto> seances) {
        this.seances = seances;
    }
}
