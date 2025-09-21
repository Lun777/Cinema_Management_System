package com.example.backend.controller;

import com.example.backend.model.Movie;
import com.example.backend.model.Poster;
import com.example.backend.model.Seance;
import com.example.backend.repository.MovieRepository;
import com.example.backend.repository.PosterRepository;
import com.example.backend.repository.SeanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    @Autowired
    private SeanceRepository seanceRepository;
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private PosterRepository posterRepository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getSchedule(
            @RequestParam(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Seance> seances = seanceRepository.findByDate(date);
        Map<Integer, Map<String, Object>> movieMap = new LinkedHashMap<>();

        for (Seance seance : seances) {
            Movie movie = seance.getMovie();
            if (movie == null) continue;
            Poster poster = posterRepository.findByMovie(movie).orElse(null);
            Integer movieId = movie.getId();
            Map<String, Object> movieDto = movieMap.get(movieId);
            if (movieDto == null) {
                movieDto = new HashMap<>();
                movieDto.put("movieId", movieId);
                movieDto.put("title", movie.getTitle());
                if (poster != null) {
                    movieDto.put("posterUrl", poster.getPosterURL());
                    movieDto.put("description", poster.getDescription());
                } else {
                    movieDto.put("posterUrl", null);
                    movieDto.put("description", null);
                }
                movieDto.put("seances", new ArrayList<>());
                movieMap.put(movieId, movieDto);
            }
            List<Map<String, Object>> seanceList = (List<Map<String, Object>>) movieDto.get("seances");
            Map<String, Object> seanceDto = new HashMap<>();
            seanceDto.put("seanceId", seance.getId());
            seanceDto.put("hallName", seance.getCinemaRoom() != null ? seance.getCinemaRoom().getCinemaRoomName() : null);
            seanceDto.put("startTime", seance.getStartTime() != null ? seance.getStartTime().toString() : null);
            seanceDto.put("endTime", seance.getEndTime() != null ? seance.getEndTime().toString() : null);
            seanceDto.put("price", seance.getPrice() != null ? seance.getPrice().doubleValue() : null);
            seanceList.add(seanceDto);
        }
        return ResponseEntity.ok(new ArrayList<>(movieMap.values()));
    }
}
