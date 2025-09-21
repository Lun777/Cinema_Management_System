package com.example.backend.repository;

import com.example.backend.model.Rating;
import com.example.backend.model.User;
import com.example.backend.model.Poster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Integer> {
    Optional<Rating> findByUserAndPoster(User user, Poster poster);
    
    // Методы для подсчета лайков и дизлайков
    long countByPosterAndIsLikeTrue(Poster poster);
    long countByPosterAndIsLikeFalse(Poster poster);
}
