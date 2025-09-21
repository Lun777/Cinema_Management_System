package com.example.backend.controller;

import com.example.backend.dto.PosterListItemDto;
import com.example.backend.dto.PosterDetailsDto;
import com.example.backend.dto.CommentDto;
import com.example.backend.model.Rating;
import com.example.backend.repository.RatingRepository;
import com.example.backend.model.Poster;
import com.example.backend.model.Movie;
import com.example.backend.model.Genre;
import com.example.backend.model.Director;
import com.example.backend.model.Comment;
import com.example.backend.model.User;
import com.example.backend.repository.PosterRepository;
import com.example.backend.repository.MovieRepository;
import com.example.backend.repository.GenreRepository;
import com.example.backend.repository.DirectorRepository;
import com.example.backend.repository.CommentRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/posters")
public class PosterController {
    @Autowired
    private PosterRepository posterRepository;
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private DirectorRepository directorRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RatingRepository ratingRepository;

    @GetMapping
    public ResponseEntity<List<PosterListItemDto>> getPosters(
            @RequestParam(value = "sortBy", defaultValue = "title") String sortBy,
            @RequestParam(value = "order", defaultValue = "asc") String order,
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "director", required = false) String director,
            @RequestParam(value = "minRating", required = false) Double minRating,
            @RequestParam(value = "search", required = false) String search
    ) {
        // Используем оптимизированный метод для загрузки всех связанных данных одним запросом
        List<Poster> posters = posterRepository.findAllWithMoviesAndGenresAndDirectors();
        
        // Фильтрация по жанру
        if (genre != null && !genre.isEmpty()) {
            posters = posters.stream().filter(p ->
                    p.getMovie() != null &&
                    p.getMovie().getGenre() != null &&
                    genre.equalsIgnoreCase(p.getMovie().getGenre().getGenreName())
            ).collect(Collectors.toList());
        }
        // Фильтрация по режиссёру
        if (director != null && !director.isEmpty()) {
            posters = posters.stream().filter(p ->
                    p.getMovie() != null &&
                    p.getMovie().getDirector() != null &&
                    director.equalsIgnoreCase(p.getMovie().getDirector().getDirectorName())
            ).collect(Collectors.toList());
        }
        // Фильтрация по рейтингу
        if (minRating != null) {
            posters = posters.stream().filter(p -> calcRating(p) >= minRating).collect(Collectors.toList());
        }
        // Поиск по названию
        if (search != null && !search.isEmpty()) {
            posters = posters.stream().filter(p ->
                    (p.getMovie() != null && p.getMovie().getTitle() != null && p.getMovie().getTitle().toLowerCase().contains(search.toLowerCase()))
            ).collect(Collectors.toList());
        }
        // Сортировка
        Comparator<Poster> comparator;
        if ("rating".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingDouble(this::calcRating);
        } else {
            comparator = Comparator.comparing(
                p -> p.getMovie() != null && p.getMovie().getTitle() != null ? p.getMovie().getTitle().toLowerCase() : "",
                Comparator.nullsLast(String::compareTo)
            );
        }
        if ("desc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }
        posters = posters.stream().sorted(comparator).collect(Collectors.toList());
        // Преобразование в DTO
        List<PosterListItemDto> dtos = posters.stream().map(p -> {
            PosterListItemDto dto = new PosterListItemDto();
            dto.setPosterId(p.getId());
            dto.setPosterImageUrl(p.getPosterURL());
            dto.setMovieTitle(p.getMovie() != null ? p.getMovie().getTitle() : null);
            if (p.getMovie() != null && p.getMovie().getGenre() != null) {
                dto.setGenre(p.getMovie().getGenre().getGenreName());
            }
            if (p.getMovie() != null && p.getMovie().getDirector() != null) {
                dto.setDirector(p.getMovie().getDirector().getDirectorName());
            }
            dto.setRating(calcRating(p));
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{posterId}")
    public ResponseEntity<?> getPosterDetails(@PathVariable Integer posterId, Authentication authentication) {
        Optional<Poster> posterOpt = posterRepository.findById(posterId);
        if (!posterOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        Poster poster = posterOpt.get();
        PosterDetailsDto dto = new PosterDetailsDto();
        
        // Заполняем данные афиши
        dto.setPosterId(poster.getId());
        dto.setPosterImageUrl(poster.getPosterURL());
        
        // Получаем количество лайков и дизлайков из таблицы рейтингов
        long likes = ratingRepository.countByPosterAndIsLikeTrue(poster);
        long dislikes = ratingRepository.countByPosterAndIsLikeFalse(poster);
        
        dto.setLikes((int) likes);
        dto.setDislikes((int) dislikes);
        dto.setRating(likes - dislikes);
        
        // Если пользователь авторизован, добавляем информацию о его оценке
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            Optional<User> userOpt = userRepository.findByEmail(username);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                Optional<Rating> ratingOpt = ratingRepository.findByUserAndPoster(user, poster);
                
                if (ratingOpt.isPresent()) {
                    Rating rating = ratingOpt.get();
                    dto.setUserRating(rating.isLike() ? "like" : "dislike");
                } else {
                    dto.setUserRating(null);
                }
            }
        }
        
        // Заполняем данные фильма, если он есть
        if (poster.getMovie() != null) {
            Movie movie = poster.getMovie();
            dto.setMovieTitle(movie.getTitle());
            dto.setMovieDescription(poster.getDescription());
            
            // Получаем жанр, если есть
            if (movie.getGenre() != null) {
                dto.setGenre(movie.getGenre().getGenreName());
            }
            
            // Получаем режиссера, если есть
            if (movie.getDirector() != null) {
                dto.setDirector(movie.getDirector().getDirectorName());
            }
        }
        
        // Получаем комментарии
        List<Comment> comments = commentRepository.findByPosterId(poster.getId());
        List<CommentDto> commentDtos = comments.stream().map(comment -> {
            CommentDto commentDto = new CommentDto();
            commentDto.setId(comment.getId());
            commentDto.setText(comment.getBody());
            User commentUser = comment.getUser();
            if (commentUser != null && commentUser.getUserData() != null) {
                commentDto.setAuthor(commentUser.getUserData().getFirstName() + " " + commentUser.getUserData().getLastName());
                // Добавляем URL аватара пользователя
                commentDto.setUserAvatarUrl(commentUser.getUserData().getIconURL());
            } else {
                commentDto.setAuthor("Anonymous");
            }
            commentDto.setCreatedAt(comment.getCreationTime());
            return commentDto;
        }).collect(Collectors.toList());
        
        dto.setComments(commentDtos);
        
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{posterId}/comments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentDto> addComment(@PathVariable Integer posterId, @RequestBody CommentDto commentDto, Authentication authentication) {
        Poster poster = posterRepository.findById(posterId).orElse(null);
        if (poster == null) {
            return ResponseEntity.notFound().build();
        }
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        // Получаем email текущего пользователя
        String email = authentication.getName();
        // Найдём пользователя в базе
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        Comment comment = new Comment();
        comment.setPoster(poster);
        comment.setBody(commentDto.getText());
        comment.setCreationTime(commentDto.getCreatedAt() != null ? commentDto.getCreatedAt() : java.time.LocalDateTime.now());
        comment.setUser(user);
        commentRepository.save(comment);
        CommentDto result = new CommentDto();
        result.setId(comment.getId());
        result.setText(comment.getBody());
        result.setCreatedAt(comment.getCreationTime());
        
        // Устанавливаем имя и фамилию пользователя вместо email
        if (user.getUserData() != null) {
            result.setAuthor(user.getUserData().getFirstName() + " " + user.getUserData().getLastName());
            // Добавляем URL аватара пользователя
            result.setUserAvatarUrl(user.getUserData().getIconURL());
        } else {
            result.setAuthor(user.getEmail());
        }
        
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Poster poster) {
        // Привязка фильма
        if (poster.getMovie() != null && poster.getMovie().getId() != null) {
            Optional<Movie> movieOpt = movieRepository.findById(poster.getMovie().getId());
            if (movieOpt.isPresent()) {
                poster.setMovie(movieOpt.get());
            } else {
                return ResponseEntity.badRequest().body("Movie not found");
            }
        } else {
            poster.setMovie(null);
        }
        // При добавлении poster лайки и дизлайки всегда 0
        poster.setLikes(0);
        poster.setDislikes(0);
        return ResponseEntity.ok(posterRepository.save(poster));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Poster updated) {
        return posterRepository.findById(id)
                .map(poster -> {
                    poster.setPosterURL(updated.getPosterURL());
                    poster.setDescription(updated.getDescription());
                    poster.setLikes(updated.getLikes());
                    poster.setDislikes(updated.getDislikes());
                    // Привязка фильма
                    if (updated.getMovie() != null && updated.getMovie().getId() != null) {
                        Optional<Movie> movieOpt = movieRepository.findById(updated.getMovie().getId());
                        if (movieOpt.isPresent()) {
                            poster.setMovie(movieOpt.get());
                        } else {
                            return ResponseEntity.badRequest().body("Movie not found");
                        }
                    } else {
                        poster.setMovie(null);
                    }
                    return ResponseEntity.ok(posterRepository.save(poster));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!posterRepository.existsById(id)) return ResponseEntity.notFound().build();
        posterRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Подсчёт рейтинга афиши (разница лайков и дизлайков)
    private double calcRating(Poster poster) {
        // Получаем количество лайков и дизлайков из таблицы рейтингов
        long likes = ratingRepository.countByPosterAndIsLikeTrue(poster);
        long dislikes = ratingRepository.countByPosterAndIsLikeFalse(poster);
        return likes - dislikes;
    }
    
    /**
     * Эндпоинт для лайка афиши
     * @param posterId ID афиши
     * @param authentication Данные аутентификации пользователя
     * @return Обновленные данные афиши
     */
    @PostMapping("/{posterId}/like")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> likePoster(@PathVariable Integer posterId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        
        // Получаем пользователя из аутентификации
        String username = authentication.getName();
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Получаем афишу
        Optional<Poster> posterOpt = posterRepository.findById(posterId);
        if (!posterOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Poster poster = posterOpt.get();
        
        // Проверяем, есть ли уже оценка от этого пользователя
        Optional<Rating> existingRating = ratingRepository.findByUserAndPoster(user, poster);
        
        if (existingRating.isPresent()) {
            Rating rating = existingRating.get();
            // Если уже стоит лайк, удаляем оценку
            if (rating.isLike()) {
                ratingRepository.delete(rating);
            } else {
                // Если стоит дизлайк, меняем на лайк
                rating.setLike(true);
                ratingRepository.save(rating);
            }
        } else {
            // Если оценки нет, создаем новую с лайком
            Rating rating = new Rating();
            rating.setLike(true);
            rating.setUser(user);
            rating.setPoster(poster);
            ratingRepository.save(rating);
        }
        
        // Обновляем информацию о лайках/дизлайках
        long likes = ratingRepository.countByPosterAndIsLikeTrue(poster);
        long dislikes = ratingRepository.countByPosterAndIsLikeFalse(poster);
        
        // Создаем ответ с обновленными данными
        PosterDetailsDto dto = new PosterDetailsDto();
        dto.setPosterId(poster.getId());
        dto.setLikes((int) likes);
        dto.setDislikes((int) dislikes);
        dto.setRating(likes - dislikes);
        
        // Добавляем информацию о текущей оценке пользователя
        existingRating = ratingRepository.findByUserAndPoster(user, poster);
        if (existingRating.isPresent()) {
            dto.setUserRating(existingRating.get().isLike() ? "like" : "dislike");
        } else {
            dto.setUserRating(null);
        }
        
        return ResponseEntity.ok(dto);
    }
    
    /**
     * Эндпоинт для дизлайка афиши
     * @param posterId ID афиши
     * @param authentication Данные аутентификации пользователя
     * @return Обновленные данные афиши
     */
    @PostMapping("/{posterId}/dislike")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> dislikePoster(@PathVariable Integer posterId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        
        // Получаем пользователя из аутентификации
        String username = authentication.getName();
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Получаем афишу
        Optional<Poster> posterOpt = posterRepository.findById(posterId);
        if (!posterOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Poster poster = posterOpt.get();
        
        // Проверяем, есть ли уже оценка от этого пользователя
        Optional<Rating> existingRating = ratingRepository.findByUserAndPoster(user, poster);
        
        if (existingRating.isPresent()) {
            Rating rating = existingRating.get();
            // Если уже стоит дизлайк, удаляем оценку
            if (!rating.isLike()) {
                ratingRepository.delete(rating);
            } else {
                // Если стоит лайк, меняем на дизлайк
                rating.setLike(false);
                ratingRepository.save(rating);
            }
        } else {
            // Если оценки нет, создаем новую с дизлайком
            Rating rating = new Rating();
            rating.setLike(false);
            rating.setUser(user);
            rating.setPoster(poster);
            ratingRepository.save(rating);
        }
        
        // Обновляем информацию о лайках/дизлайках
        long likes = ratingRepository.countByPosterAndIsLikeTrue(poster);
        long dislikes = ratingRepository.countByPosterAndIsLikeFalse(poster);
        
        // Создаем ответ с обновленными данными
        PosterDetailsDto dto = new PosterDetailsDto();
        dto.setPosterId(poster.getId());
        dto.setLikes((int) likes);
        dto.setDislikes((int) dislikes);
        dto.setRating(likes - dislikes);
        
        // Добавляем информацию о текущей оценке пользователя
        existingRating = ratingRepository.findByUserAndPoster(user, poster);
        if (existingRating.isPresent()) {
            dto.setUserRating(existingRating.get().isLike() ? "like" : "dislike");
        } else {
            dto.setUserRating(null);
        }
        
        return ResponseEntity.ok(dto);
    }
    
    /**
     * Эндпоинт для получения изображения афиши по имени файла
     * @param filename Имя файла изображения
     * @return Изображение в виде бинарных данных
     */
    @GetMapping("/image/{filename:.+}")
    public ResponseEntity<?> getPosterImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get("uploads/posters").resolve(filename);
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            // Определяем MIME-тип по расширению файла
            String contentType = "image/jpeg";
            if (filename.endsWith(".png")) {
                contentType = "image/png";
            } else if (filename.endsWith(".gif")) {
                contentType = "image/gif";
            }
            
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(Files.readAllBytes(filePath));
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error loading poster image");
        }
    }
}
