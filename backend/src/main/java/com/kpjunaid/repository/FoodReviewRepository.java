package com.kpjunaid.repository;

import com.kpjunaid.entity.FoodReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodReviewRepository extends JpaRepository<FoodReview, Long> {
    List<FoodReview> findAllByOrderByCreatedAtDesc();
}
