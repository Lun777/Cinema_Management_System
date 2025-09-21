package com.example.backend.controller;

import com.example.backend.model.Director;
import com.example.backend.repository.DirectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.Cacheable;

@RestController
@RequestMapping("/api/directors")
public class DirectorController {
    @Autowired
    private DirectorRepository directorRepository;
    
    @GetMapping
    @Cacheable("directors")
    public ResponseEntity<?> getAllDirectors() {
        return ResponseEntity.ok(directorRepository.findAll().stream()
            .map(director -> {
                return Map.of(
                    "id", director.getId(),
                    "directorName", director.getDirectorName()
                );
            })
            .collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Director director) {
        // Проверка уникальности имени режиссера
        if (directorRepository.findAll().stream().anyMatch(d -> d.getDirectorName().equalsIgnoreCase(director.getDirectorName()))) {
            return ResponseEntity.badRequest().body("Director name already exists");
        }
        Director newDirector = new Director();
        newDirector.setDirectorName(director.getDirectorName());
        return ResponseEntity.ok(directorRepository.save(newDirector));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Director> update(@PathVariable Integer id, @RequestBody Director updated) {
        return directorRepository.findById(id)
                .map(director -> {
                    director.setDirectorName(updated.getDirectorName());
                    return ResponseEntity.ok(directorRepository.save(director));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!directorRepository.existsById(id)) return ResponseEntity.notFound().build();
        directorRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
