package com.example.backend.controller;

import com.example.backend.model.*;
import com.example.backend.repository.*;
import com.example.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Comparator;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private DirectorRepository directorRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private PosterRepository posterRepository;

    @Autowired
    private SeanceRepository seanceRepository;

    @Autowired
    private CinemaRoomRepository cinemaRoomRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private SeatReservationRepository seatReservationRepository;
    
    @Autowired
    private UserDataRepository userDataRepository;
    
    @Autowired
    private UserService userService;

    // ============ Пользователи ============

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<User> users = userRepository.findAll();
        
        List<Map<String, Object>> result = users.stream()
                .filter(user -> !user.getUserType().name().equals("ADMIN"))
                .map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("email", user.getEmail());
            userMap.put("userType", user.getUserType());
            userMap.put("isBlocked", user.isBlocked());

            UserData userData = user.getUserData();
            if (userData != null) {
                userMap.put("firstName", userData.getFirstName());
                userMap.put("lastName", userData.getLastName());
                userMap.put("phoneNumber", userData.getPhone());
                // Ensure gender is returned in lowercase
                String gender = userData.getGender();
                userMap.put("gender", gender != null ? gender.toLowerCase() : null);
                userMap.put("balance", userData.getCash());
                userMap.put("avatarUrl", userData.getIconURL());
            }
            
            return userMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> userData) {
        try {
            // Check if email already exists
            String email = (String) userData.get("email");
            if (userRepository.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest().body("Пользователь с таким email уже существует");
            }
            
            // Create new user
            User user = new User(); // Ensure ID is null for new user
            user.setEmail(email);
            
            // Set password (you might want to add password validation)
            String password = (String) userData.get("password");
            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Пароль не может быть пустым");
            }
            user.setPassword(password); // Пароль будет зашифрован в userService.save()
            
            // Set user role
            String userType = (String) userData.get("userType");
            if (userType != null) {
                try {
                    UserRole role = UserRole.valueOf(userType.toUpperCase());
                    user.setUserType(role);
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().body("Недопустимая роль пользователя");
                }
            } else {
                user.setUserType(UserRole.USER); // Default role
            }
            
            // Set blocked status
            Boolean isBlocked = (Boolean) userData.get("isBlocked");
            user.setBlocked(isBlocked != null && isBlocked);
            
            // Create user data
            UserData newUserData = new UserData();
            newUserData.setFirstName((String) userData.get("firstName"));
            newUserData.setLastName((String) userData.get("lastName"));
            // Проверяем наличие телефона и возвращаем ошибку, если он не указан
            String phone = (String) userData.get("phoneNumber");
            if (phone == null || phone.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Номер телефона обязателен для заполнения");
            }
            newUserData.setPhone(phone);
            
            String gender = (String) userData.get("gender");
            if (gender != null) {
                // Convert gender to lowercase before saving
                newUserData.setGender(gender.toLowerCase());
            }
            
            // Set default balance
            newUserData.setCash(0);
            
            // Set avatar URL (default or provided)
            String avatarUrl = (String) userData.get("avatarUrl");
            if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
                newUserData.setIconURL(avatarUrl);
            } else {
                // Default avatar URL
                newUserData.setIconURL("https://abrakadabra.fun/uploads/posts/2021-12/1640528661_1-abrakadabra-fun-p-serii-chelovek-na-avu-1.png");
            }
            
            // Сохраняем пользователя через UserService, чтобы зашифровать пароль
            User savedUser = userService.save(user);
            
            // Теперь устанавливаем связь между сохраненным пользователем и данными пользователя
            newUserData.setUser(savedUser);
            userDataRepository.save(newUserData);
            
            // Обновляем пользователя с установленными данными
            savedUser.setUserData(newUserData);
            savedUser = userRepository.save(savedUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", savedUser.getId());
            response.put("email", savedUser.getEmail());
            response.put("userType", savedUser.getUserType());
            response.put("isBlocked", savedUser.isBlocked());
            response.put("firstName", newUserData.getFirstName());
            response.put("lastName", newUserData.getLastName());
            response.put("phoneNumber", newUserData.getPhone());
            // Ensure gender is returned in lowercase
            String genderResponse = newUserData.getGender();
            response.put("gender", genderResponse != null ? genderResponse.toLowerCase() : null);
            response.put("balance", newUserData.getCash());
            response.put("avatarUrl", newUserData.getIconURL());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при создании пользователя: " + e.getMessage());
        }
    }

    @PostMapping("/users/{userId}/toggle-block")
    public ResponseEntity<?> toggleUserBlock(@PathVariable Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        
        // Нельзя блокировать администраторов
        if (user.getUserType() == UserRole.ADMIN) {
            return ResponseEntity.badRequest().body("Нельзя блокировать администраторов");
        }
        
        user.setBlocked(!user.isBlocked());
        userRepository.save(user);
        
        return ResponseEntity.ok(Map.of(
            "id", user.getId(),
            "isBlocked", user.isBlocked()
        ));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            // Нельзя удалять администраторов
            if (user.getUserType() == UserRole.ADMIN) {
                return ResponseEntity.badRequest().body("Нельзя удалять администраторов");
            }
            
            // Удаляем все билеты пользователя
            List<Ticket> tickets = ticketRepository.findByUser(user);
            if (!tickets.isEmpty()) {
                // Возвращаем деньги за билеты на будущие сеансы
                LocalDateTime currentTime = LocalDateTime.now();
                for (Ticket ticket : tickets) {
                    if (ticket.getSeance().getStartTime().isAfter(currentTime)) {
                        // Добавляем деньги на счет пользователя
                        UserData userData = user.getUserData();
                        // Преобразуем BigDecimal в double для работы с полем cash
                        double currentCash = userData.getCash();
                        double ticketPrice = ticket.getPrice().doubleValue();
                        userData.setCash(currentCash + ticketPrice);
                        userDataRepository.save(userData);
                    }
                }
                ticketRepository.deleteAll(tickets);
            }
            
            // Удаляем все бронирования пользователя
            List<SeatReservation> reservations = seatReservationRepository.findByUser(user);
            if (!reservations.isEmpty()) {
                seatReservationRepository.deleteAll(reservations);
            }
            
            // Удаляем данные пользователя, если они есть
            UserData userData = user.getUserData();
            if (userData != null) {
                user.setUserData(null); // Отсоединяем связь
                userRepository.save(user); // Сохраняем пользователя без связи с данными
                userDataRepository.delete(userData); // Удаляем данные
            }
            
            // Теперь удаляем самого пользователя
            userRepository.delete(user);
            return ResponseEntity.ok().body("Пользователь успешно удален");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении пользователя: " + e.getMessage());
        }
    }

    // ============ Жанры ============

    @GetMapping("/genres")
    public ResponseEntity<List<Genre>> getAllGenres() {
        return ResponseEntity.ok(genreRepository.findAll());
    }

    @PostMapping("/genres")
    public ResponseEntity<Genre> createGenre(@RequestBody Genre genre) {
        // Clear any ID to avoid primary key conflicts
        genre.setId(null);
        return ResponseEntity.ok(genreRepository.save(genre));
    }

    @PutMapping("/genres/{id}")
    public ResponseEntity<Genre> updateGenre(@PathVariable Integer id, @RequestBody Genre genreDetails) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Жанр не найден"));
        
        genre.setGenreName(genreDetails.getGenreName());
        
        return ResponseEntity.ok(genreRepository.save(genre));
    }

    @DeleteMapping("/genres/{id}")
    public ResponseEntity<?> deleteGenre(@PathVariable Integer id) {
        try {
            Genre genre = genreRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Жанр не найден"));
            
            // Получаем все фильмы, связанные с этим жанром
            List<Movie> movies = movieRepository.findByGenreId(id);
            int deletedMoviesCount = movies.size();
            
            // Удаляем все связанные фильмы
            for (Movie movie : movies) {
                // Удаляем все сеансы фильма
                List<Seance> seances = seanceRepository.findByMovieId(movie.getId());
                for (Seance seance : seances) {
                    // Удаляем все билеты для этого сеанса
                    List<Ticket> tickets = ticketRepository.findBySeance(seance);
                    ticketRepository.deleteAll(tickets);
                    
                    // Удаляем все бронирования для этого сеанса
                    List<SeatReservation> reservations = seatReservationRepository.findBySeance(seance);
                    seatReservationRepository.deleteAll(reservations);
                }
                // Удаляем все сеансы фильма
                seanceRepository.deleteAll(seances);
                
                // Удаляем постер фильма, если он есть
                if (movie.getPoster() != null) {
                    posterRepository.delete(movie.getPoster());
                }
                
                // Удаляем сам фильм
                movieRepository.delete(movie);
            }
            
            // Теперь удаляем сам жанр
            genreRepository.delete(genre);
            
            return ResponseEntity.ok().body("Жанр успешно удален. Удалено связанных фильмов: " + deletedMoviesCount);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении жанра: " + e.getMessage());
        }
    }

    // ============ Режиссёры ============

    @GetMapping("/directors")
    // ... (rest of the code remains the same)
    public ResponseEntity<List<Director>> getAllDirectors() {
        return ResponseEntity.ok(directorRepository.findAll());
    }

    @PostMapping("/directors")
    public ResponseEntity<Director> createDirector(@RequestBody Director director) {
        // Clear any ID to avoid primary key conflicts
        director.setId(null);
        return ResponseEntity.ok(directorRepository.save(director));
    }

    @PutMapping("/directors/{id}")
    public ResponseEntity<Director> updateDirector(@PathVariable Integer id, @RequestBody Director directorDetails) {
        Director director = directorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Режиссёр не найден"));
        
        director.setDirectorName(directorDetails.getDirectorName());
        
        return ResponseEntity.ok(directorRepository.save(director));
    }

    @DeleteMapping("/directors/{id}")
    public ResponseEntity<?> deleteDirector(@PathVariable Integer id) {
        try {
            Director director = directorRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Режиссёр не найден"));
            
            // Получаем все фильмы, связанные с этим режиссёром
            List<Movie> movies = movieRepository.findByDirectorId(id);
            int deletedMoviesCount = movies.size();
            
            // Удаляем все связанные фильмы
            for (Movie movie : movies) {
                // Удаляем все сеансы фильма
                List<Seance> seances = seanceRepository.findByMovieId(movie.getId());
                for (Seance seance : seances) {
                    // Удаляем все билеты для этого сеанса
                    List<Ticket> tickets = ticketRepository.findBySeance(seance);
                    ticketRepository.deleteAll(tickets);
                    
                    // Удаляем все бронирования для этого сеанса
                    List<SeatReservation> reservations = seatReservationRepository.findBySeance(seance);
                    seatReservationRepository.deleteAll(reservations);
                }
                // Удаляем все сеансы фильма
                seanceRepository.deleteAll(seances);
                
                // Удаляем постер фильма, если он есть
                if (movie.getPoster() != null) {
                    posterRepository.delete(movie.getPoster());
                }
                
                // Удаляем сам фильм
                movieRepository.delete(movie);
            }
            
            // Теперь удаляем самого режиссёра
            directorRepository.delete(director);
            
            return ResponseEntity.ok().body("Режиссёр успешно удален. Удалено связанных фильмов: " + deletedMoviesCount);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении режиссёра: " + e.getMessage());
        }
    }

    // ============ Фильмы ============

    @GetMapping("/movies")
    public ResponseEntity<List<Map<String, Object>>> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        
        List<Map<String, Object>> result = movies.stream().map(movie -> {
            Map<String, Object> movieMap = new HashMap<>();
            movieMap.put("id", movie.getId());
            movieMap.put("title", movie.getTitle());
            movieMap.put("duration", movie.getDuration());
            movieMap.put("releaseDate", movie.getReleaseDate());
            
            if (movie.getPoster() != null) {
                movieMap.put("description", movie.getPoster().getDescription());
            }
            
            if (movie.getDirector() != null) {
                Map<String, Object> directorMap = new HashMap<>();
                directorMap.put("id", movie.getDirector().getId());
                directorMap.put("directorName", movie.getDirector().getDirectorName());
                movieMap.put("director", directorMap);
            }
            
            if (movie.getGenre() != null) {
                Map<String, Object> genreMap = new HashMap<>();
                genreMap.put("id", movie.getGenre().getId());
                genreMap.put("genreName", movie.getGenre().getGenreName());
                movieMap.put("genre", genreMap);
            }
            
            if (movie.getPoster() != null) {
                Map<String, Object> posterMap = new HashMap<>();
                posterMap.put("id", movie.getPoster().getId());
                posterMap.put("posterURL", movie.getPoster().getPosterURL());
                movieMap.put("poster", posterMap);
            }
            
            return movieMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/movies")
    public ResponseEntity<?> createMovie(@RequestBody Map<String, Object> movieData) {
        try {
            // Check if an ID is being passed and remove it to avoid conflicts
            if (movieData.containsKey("id")) {
                movieData.remove("id");
            }
            
            Movie movie = new Movie();
            movie.setId(null); // Explicitly set ID to null
            movie.setTitle((String) movieData.get("title"));
            movie.setDuration((Integer) movieData.get("duration"));
            movie.setReleaseDate(java.time.LocalDate.parse((String) movieData.get("releaseDate")));
            
            // Initialize collections to avoid null pointer exceptions
            if (movie.getSeances() == null) {
                movie.setSeances(new ArrayList<>());
            }
            
            // Установка режиссёра
            Integer directorId = (Integer) movieData.get("directorId");
            if (directorId != null) {
                Director director = directorRepository.findById(directorId)
                        .orElseThrow(() -> new RuntimeException("Режиссёр не найден"));
                movie.setDirector(director);
            }
            
            // Установка жанра
            Integer genreId = (Integer) movieData.get("genreId");
            if (genreId != null) {
                Genre genre = genreRepository.findById(genreId)
                        .orElseThrow(() -> new RuntimeException("Жанр не найден"));
                movie.setGenre(genre);
            }
            
            Movie savedMovie = movieRepository.save(movie);
            
            return ResponseEntity.ok(savedMovie);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при создании фильма: " + e.getMessage());
        }
    }

    @PutMapping("/movies/{id}")
    public ResponseEntity<?> updateMovie(@PathVariable Integer id, @RequestBody Map<String, Object> movieData) {
        try {
            Movie movie = movieRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Фильм не найден"));
            
            if (movieData.containsKey("title")) {
                movie.setTitle((String) movieData.get("title"));
            }
            
            if (movieData.containsKey("duration")) {
                movie.setDuration((Integer) movieData.get("duration"));
            }
            
            if (movieData.containsKey("releaseDate")) {
                movie.setReleaseDate(java.time.LocalDate.parse((String) movieData.get("releaseDate")));
            }
            
            // Обновление режиссёра
            if (movieData.containsKey("directorId")) {
                Integer directorId = (Integer) movieData.get("directorId");
                if (directorId != null) {
                    Director director = directorRepository.findById(directorId)
                            .orElseThrow(() -> new RuntimeException("Режиссёр не найден"));
                    movie.setDirector(director);
                } else {
                    movie.setDirector(null);
                }
            }
            
            // Обновление жанра
            if (movieData.containsKey("genreId")) {
                Integer genreId = (Integer) movieData.get("genreId");
                if (genreId != null) {
                    Genre genre = genreRepository.findById(genreId)
                            .orElseThrow(() -> new RuntimeException("Жанр не найден"));
                    movie.setGenre(genre);
                } else {
                    movie.setGenre(null);
                }
            }
            
            Movie updatedMovie = movieRepository.save(movie);
            
            return ResponseEntity.ok(updatedMovie);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при обновлении фильма: " + e.getMessage());
        }
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<?> deleteMovie(@PathVariable Integer id) {
        try {
            Movie movie = movieRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Фильм не найден"));
            
            // Проверяем, используется ли фильм в сеансах
            List<Seance> seances = seanceRepository.findByMovieId(id);
            if (!seances.isEmpty()) {
                return ResponseEntity.badRequest().body("Нельзя удалить фильм, который используется в сеансах");
            }
            
            movieRepository.delete(movie);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении фильма: " + e.getMessage());
        }
    }

    // ============ Афиши (Постеры) ============

    @GetMapping("/posters")
    public ResponseEntity<List<Map<String, Object>>> getAllPosters() {
        List<Poster> posters = posterRepository.findAll();
        
        List<Map<String, Object>> result = posters.stream().map(poster -> {
            Map<String, Object> posterMap = new HashMap<>();
            posterMap.put("id", poster.getId());
            posterMap.put("imageUrl", poster.getPosterURL());
            posterMap.put("description", poster.getDescription());
            
            if (poster.getMovie() != null) {
                Map<String, Object> movieMap = new HashMap<>();
                movieMap.put("id", poster.getMovie().getId());
                movieMap.put("title", poster.getMovie().getTitle());
                posterMap.put("movie", movieMap);
            }
            
            return posterMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/posters")
    public ResponseEntity<?> createPoster(
            @RequestParam("description") String description,
            @RequestParam("movieId") Integer movieId,
            @RequestParam(value = "image", required = true) MultipartFile imageFile) {
        try {
            // Проверка наличия изображения
            if (imageFile.isEmpty()) {
                return ResponseEntity.badRequest().body("Необходимо загрузить изображение");
            }
            
            // Создаем директорию для загрузки, если она не существует
            Path uploadDir = Paths.get("uploads/posters");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // Генерируем уникальное имя файла
            String originalFilename = imageFile.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID().toString() + fileExtension;
            
            // Сохраняем файл
            Path filePath = uploadDir.resolve(newFilename);
            Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Создаем новый постер
            Poster poster = new Poster();
            // НЕ устанавливаем ID, чтобы база данных сгенерировала его автоматически
            poster.setPosterURL(newFilename);
            poster.setDescription(description);
            
            // Инициализируем лайки и дизлайки
            poster.setLikes(0);
            poster.setDislikes(0);
            
            // Инициализируем коллекции
            if (poster.getRatings() == null) {
                poster.setRatings(new ArrayList<>());
            }
            if (poster.getComments() == null) {
                poster.setComments(new ArrayList<>());
            }
            
            // Установка фильма
            if (movieId != null) {
                Movie movie = movieRepository.findById(movieId)
                        .orElseThrow(() -> new RuntimeException("Фильм не найден"));
                poster.setMovie(movie);
                movie.setPoster(poster);
            }
            
            Poster savedPoster = posterRepository.save(poster);
            
            return ResponseEntity.ok(savedPoster);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при создании афиши: " + e.getMessage());
        }
    }

    @PutMapping("/posters/{id}")
    public ResponseEntity<?> updatePoster(
            @PathVariable Integer id,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "movieId", required = false) Integer movieId,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) {
        try {
            Poster poster = posterRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Афиша не найдена"));
            
            // Обновляем описание, если оно предоставлено
            if (description != null) {
                poster.setDescription(description);
            }
            
            // Обновляем изображение, если оно предоставлено
            if (imageFile != null && !imageFile.isEmpty()) {
                // Создаем директорию для загрузки, если она не существует
                Path uploadDir = Paths.get("uploads/posters");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }
                
                // Удаляем старый файл, если он существует
                if (poster.getPosterURL() != null) {
                    try {
                        Path oldFilePath = uploadDir.resolve(poster.getPosterURL());
                        Files.deleteIfExists(oldFilePath);
                    } catch (IOException e) {
                        // Игнорируем ошибку удаления старого файла
                    }
                }
                
                // Генерируем уникальное имя файла
                String originalFilename = imageFile.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String newFilename = UUID.randomUUID().toString() + fileExtension;
                
                // Сохраняем файл
                Path filePath = uploadDir.resolve(newFilename);
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                
                // Обновляем URL постера
                poster.setPosterURL(newFilename);
            }
            
            // Обновление фильма
            if (movieId != null) {
                Movie movie = movieRepository.findById(movieId)
                        .orElseThrow(() -> new RuntimeException("Фильм не найден"));
                
                // Если у фильма уже есть постер, удаляем связь
                if (movie.getPoster() != null && movie.getPoster().getId() != poster.getId()) {
                    Poster oldPoster = movie.getPoster();
                    oldPoster.setMovie(null);
                    posterRepository.save(oldPoster);
                }
                
                poster.setMovie(movie);
                movie.setPoster(poster);
            }
            
            Poster updatedPoster = posterRepository.save(poster);
            
            return ResponseEntity.ok(updatedPoster);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при обновлении афиши: " + e.getMessage());
        }
    }

    @DeleteMapping("/posters/{id}")
    public ResponseEntity<?> deletePoster(@PathVariable Integer id) {
        try {
            Poster poster = posterRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Афиша не найдена"));
            
            // Если у постера есть фильм, удаляем связь
            if (poster.getMovie() != null) {
                Movie movie = poster.getMovie();
                movie.setPoster(null);
                movieRepository.save(movie);
            }
            
            // Удаляем файл постера, если он существует
            if (poster.getPosterURL() != null) {
                try {
                    Path filePath = Paths.get("uploads/posters").resolve(poster.getPosterURL());
                    Files.deleteIfExists(filePath);
                } catch (IOException e) {
                    // Игнорируем ошибку удаления файла
                }
            }
            
            posterRepository.delete(poster);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении афиши: " + e.getMessage());
        }
    }

    // ============ Сеансы ============

    @GetMapping("/seances")
    public ResponseEntity<List<Map<String, Object>>> getAllSeances() {
        List<Seance> seances = seanceRepository.findAll();
        
        // Сортировка сеансов по дате начала (startTime)
        seances.sort(Comparator.comparing(Seance::getStartTime));
        
        List<Map<String, Object>> result = seances.stream().map(seance -> {
            Map<String, Object> seanceMap = new HashMap<>();
            seanceMap.put("id", seance.getId());
            seanceMap.put("startTime", seance.getStartTime());
            seanceMap.put("endTime", seance.getEndTime());
            seanceMap.put("price", seance.getPrice());
            
            if (seance.getMovie() != null) {
                Map<String, Object> movieMap = new HashMap<>();
                movieMap.put("id", seance.getMovie().getId());
                movieMap.put("title", seance.getMovie().getTitle());
                seanceMap.put("movie", movieMap);
            }
            
            if (seance.getCinemaRoom() != null) {
                Map<String, Object> cinemaRoomMap = new HashMap<>();
                cinemaRoomMap.put("id", seance.getCinemaRoom().getId());
                cinemaRoomMap.put("cinemaRoomName", seance.getCinemaRoom().getCinemaRoomName());
                seanceMap.put("cinemaRoom", cinemaRoomMap);
            }
            
            return seanceMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/seances")
    public ResponseEntity<?> createSeance(@RequestBody Map<String, Object> seanceData) {
        try {
            // Check if an ID is being passed and remove it to avoid conflicts
            if (seanceData.containsKey("id")) {
                seanceData.remove("id");
            }
            
            Seance seance = new Seance();
            seance.setId(null); // Explicitly set ID to null
            
            // Initialize collections to avoid null pointer exceptions
            if (seance.getSeatReservations() == null) {
                seance.setSeatReservations(new ArrayList<>());
            }
            if (seance.getTickets() == null) {
                seance.setTickets(new ArrayList<>());
            }
            
            // Установка фильма
            Integer movieId = (Integer) seanceData.get("movieId");
            if (movieId != null) {
                Movie movie = movieRepository.findById(movieId)
                        .orElseThrow(() -> new RuntimeException("Фильм не найден"));
                seance.setMovie(movie);
            } else {
                return ResponseEntity.badRequest().body("Необходимо указать фильм");
            }
            
            // Установка кинозала
            Integer cinemaRoomId = (Integer) seanceData.get("cinemaRoomId");
            if (cinemaRoomId != null) {
                CinemaRoom cinemaRoom = cinemaRoomRepository.findById(cinemaRoomId)
                        .orElseThrow(() -> new RuntimeException("Кинозал не найден"));
                seance.setCinemaRoom(cinemaRoom);
            } else {
                return ResponseEntity.badRequest().body("Необходимо указать кинозал");
            }
            
            // Установка времени начала и окончания
            seance.setStartTime(java.time.LocalDateTime.parse((String) seanceData.get("startTime")));
            seance.setEndTime(java.time.LocalDateTime.parse((String) seanceData.get("endTime")));
            
            // Установка цены
            seance.setPrice(new BigDecimal((String) seanceData.get("price")));
            
            Seance savedSeance = seanceRepository.save(seance);
            
            return ResponseEntity.ok(savedSeance);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при создании сеанса: " + e.getMessage());
        }
    }

    @PutMapping("/seances/{id}")
    public ResponseEntity<?> updateSeance(@PathVariable Integer id, @RequestBody Map<String, Object> seanceData) {
        try {
            Seance seance = seanceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Сеанс не найден"));
            
            // Обновление фильма
            if (seanceData.containsKey("movieId")) {
                Integer movieId = (Integer) seanceData.get("movieId");
                if (movieId != null) {
                    Movie movie = movieRepository.findById(movieId)
                            .orElseThrow(() -> new RuntimeException("Фильм не найден"));
                    seance.setMovie(movie);
                }
            }
            
            // Обновление кинозала
            if (seanceData.containsKey("cinemaRoomId")) {
                Integer cinemaRoomId = (Integer) seanceData.get("cinemaRoomId");
                if (cinemaRoomId != null) {
                    CinemaRoom cinemaRoom = cinemaRoomRepository.findById(cinemaRoomId)
                            .orElseThrow(() -> new RuntimeException("Кинозал не найден"));
                    seance.setCinemaRoom(cinemaRoom);
                }
            }
            
            // Обновление времени начала
            if (seanceData.containsKey("startTime")) {
                seance.setStartTime(java.time.LocalDateTime.parse((String) seanceData.get("startTime")));
            }
            
            // Обновление времени окончания
            if (seanceData.containsKey("endTime")) {
                seance.setEndTime(java.time.LocalDateTime.parse((String) seanceData.get("endTime")));
            }
            
            // Обновление цены
            if (seanceData.containsKey("price")) {
                seance.setPrice(new BigDecimal((String) seanceData.get("price")));
            }
            
            Seance updatedSeance = seanceRepository.save(seance);
            
            return ResponseEntity.ok(updatedSeance);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при обновлении сеанса: " + e.getMessage());
        }
    }

    @DeleteMapping("/seances/{id}")
    public ResponseEntity<?> deleteSeance(@PathVariable Integer id) {
        try {
            Seance seance = seanceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Сеанс не найден"));
            
            // Получаем текущее время
            LocalDateTime currentTime = LocalDateTime.now();
            
            // Проверяем, закончился ли уже сеанс (время окончания в прошлом)
            boolean isSeanceEnded = seance.getEndTime().isBefore(currentTime);
            
            // Проверяем, начался ли уже сеанс (время начала в прошлом)
            boolean isSeanceStarted = seance.getStartTime().isBefore(currentTime);
            
            // Обработка случая, когда сеанс уже закончился
            if (isSeanceEnded) {
                // Удаляем все резервации и билеты без возврата денег
                List<SeatReservation> reservations = seance.getSeatReservations();
                for (SeatReservation reservation : reservations) {
                    seatReservationRepository.delete(reservation);
                }
                
                List<Ticket> tickets = seance.getTickets();
                for (Ticket ticket : tickets) {
                    ticketRepository.delete(ticket);
                }
                
                seanceRepository.delete(seance);
                return ResponseEntity.ok().body("Сеанс успешно удален вместе со всеми резервациями и билетами");
            }
            // Обработка случая, когда сеанс уже начался, но еще не закончился
            else if (isSeanceStarted) {
                // Удаляем все резервации и билеты с возвратом денег пользователям
                List<SeatReservation> reservations = seance.getSeatReservations();
                for (SeatReservation reservation : reservations) {
                    seatReservationRepository.delete(reservation);
                }
                
                List<Ticket> tickets = seance.getTickets();
                for (Ticket ticket : tickets) {
                    // Возвращаем деньги пользователю
                    User user = ticket.getUser();
                    UserData userData = user.getUserData();
                    if (userData != null) {
                        // Возвращаем стоимость билета на счет пользователя
                        double currentCash = userData.getCash();
                        double ticketPrice = ticket.getPrice().doubleValue();
                        userData.setCash(currentCash + ticketPrice);
                        userDataRepository.save(userData);
                    }
                    
                    ticketRepository.delete(ticket);
                }
                
                seanceRepository.delete(seance);
                return ResponseEntity.ok().body("Сеанс успешно удален. Деньги за билеты возвращены пользователям.");
            }
            // Обработка случая, когда сеанс еще не начался
            else {
                // Проверяем, есть ли у сеанса билеты или резервации
                if (!seance.getTickets().isEmpty() || !seance.getSeatReservations().isEmpty()) {
                    // Удаляем все резервации и билеты с возвратом денег пользователям
                    List<SeatReservation> reservations = seance.getSeatReservations();
                    for (SeatReservation reservation : reservations) {
                        seatReservationRepository.delete(reservation);
                    }
                    
                    List<Ticket> tickets = seance.getTickets();
                    for (Ticket ticket : tickets) {
                        // Возвращаем деньги пользователю
                        User user = ticket.getUser();
                        UserData userData = user.getUserData();
                        if (userData != null) {
                            // Возвращаем стоимость билета на счет пользователя
                            double currentCash = userData.getCash();
                            double ticketPrice = ticket.getPrice().doubleValue();
                            userData.setCash(currentCash + ticketPrice);
                            userDataRepository.save(userData);
                        }
                        
                        ticketRepository.delete(ticket);
                    }
                }
                
                seanceRepository.delete(seance);
                return ResponseEntity.ok().body("Сеанс успешно удален. Деньги за билеты возвращены пользователям.");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении сеанса: " + e.getMessage());
        }
    }

    // ============ Кинозалы ============

    @GetMapping("/cinema-rooms")
    public ResponseEntity<List<CinemaRoom>> getAllCinemaRooms() {
        return ResponseEntity.ok(cinemaRoomRepository.findAll());
    }

    @PostMapping("/cinema-rooms")
    public ResponseEntity<?> createCinemaRoom(@RequestBody Map<String, Object> cinemaRoomData) {
        try {
            // Получаем данные из запроса
            String cinemaRoomName = (String) cinemaRoomData.get("cinemaRoomName");
            Object capacityObj = cinemaRoomData.get("totalSeats");
            
            // Проверяем, что название не пустое
            if (cinemaRoomName == null || cinemaRoomName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Название кинозала не может быть пустым");
            }
            
            // Проверяем, что количество мест указано
            if (capacityObj == null) {
                return ResponseEntity.badRequest().body("Количество мест должно быть указано");
            }
            
            // Преобразуем количество мест в Integer
            Integer totalSeats;
            if (capacityObj instanceof Integer) {
                totalSeats = (Integer) capacityObj;
            } else if (capacityObj instanceof String) {
                try {
                    totalSeats = Integer.parseInt((String) capacityObj);
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body("Некорректное значение количества мест");
                }
            } else {
                return ResponseEntity.badRequest().body("Некорректное значение количества мест");
            }
            
            // Проверяем, что количество мест кратно 10
            if (totalSeats % 10 != 0) {
                return ResponseEntity.badRequest().body("Количество мест должно быть кратно 10");
            }
            
            // Проверяем, что количество мест не превышает 260 (26 рядов по 10 мест)
            if (totalSeats > 260) {
                return ResponseEntity.badRequest().body("Количество мест не может превышать 260 (26 рядов по 10 мест)");
            }
            
            // Проверяем, что количество мест положительное
            if (totalSeats <= 0) {
                return ResponseEntity.badRequest().body("Количество мест должно быть положительным числом");
            }
            
            // Создаем новый кинозал
            CinemaRoom cinemaRoom = new CinemaRoom();
            cinemaRoom.setCinemaRoomName(cinemaRoomName);
            cinemaRoom.setTotalSeats(totalSeats);
            
            // Сохраняем кинозал в базе данных
            CinemaRoom savedCinemaRoom = cinemaRoomRepository.save(cinemaRoom);
            
            // Создаем места для кинозала
            int rows = totalSeats / 10; // Количество рядов (по 10 мест в каждом)
            
            for (int rowIndex = 0; rowIndex < rows; rowIndex++) {
                // Используем заглавные буквы латинского алфавита для обозначения рядов (A, B, C, ...)
                char rowLetter = (char) ('A' + rowIndex);
                
                for (int seatNumber = 1; seatNumber <= 10; seatNumber++) {
                    Seat seat = new Seat();
                    seat.setRow(rowLetter);
                    seat.setSeatNumber(seatNumber);
                    seat.setCinemaRoom(savedCinemaRoom);
                    
                    // Инициализируем коллекции
                    if (seat.getSeatReservations() == null) {
                        seat.setSeatReservations(new ArrayList<>());
                    }
                    if (seat.getTickets() == null) {
                        seat.setTickets(new ArrayList<>());
                    }
                    
                    savedCinemaRoom.addSeat(seat);
                }
            }
            
            // Сохраняем кинозал с местами
            savedCinemaRoom = cinemaRoomRepository.save(savedCinemaRoom);
            
            return ResponseEntity.ok(savedCinemaRoom);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при создании кинозала: " + e.getMessage());
        }
    }

    @PutMapping("/cinema-rooms/{id}")
    public ResponseEntity<?> updateCinemaRoom(@PathVariable Integer id, @RequestBody Map<String, Object> cinemaRoomData) {
        try {
            CinemaRoom cinemaRoom = cinemaRoomRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Кинозал не найден"));
            
            // Обновляем название кинозала, если оно предоставлено
            if (cinemaRoomData.containsKey("cinemaRoomName")) {
                String cinemaRoomName = (String) cinemaRoomData.get("cinemaRoomName");
                if (cinemaRoomName == null || cinemaRoomName.trim().isEmpty()) {
                    return ResponseEntity.badRequest().body("Название кинозала не может быть пустым");
                }
                cinemaRoom.setCinemaRoomName(cinemaRoomName);
            }
            
            // Обновление количества мест не поддерживается, так как это потребует
            // пересоздания всех мест, что может нарушить существующие бронирования и билеты
            
            CinemaRoom updatedCinemaRoom = cinemaRoomRepository.save(cinemaRoom);
            
            return ResponseEntity.ok(updatedCinemaRoom);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при обновлении кинозала: " + e.getMessage());
        }
    }

    @DeleteMapping("/cinema-rooms/{id}")
    public ResponseEntity<?> deleteCinemaRoom(@PathVariable Integer id) {
        try {
            CinemaRoom cinemaRoom = cinemaRoomRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Кинозал не найден"));
            
            // Проверяем, используется ли кинозал в сеансах
            List<Seance> seances = seanceRepository.findByCinemaRoomId(id);
            if (!seances.isEmpty()) {
                return ResponseEntity.badRequest().body("Нельзя удалить кинозал, который используется в сеансах");
            }
            
            cinemaRoomRepository.delete(cinemaRoom);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при удалении кинозала: " + e.getMessage());
        }
    }
}
