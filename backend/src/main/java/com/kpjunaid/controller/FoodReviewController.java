package com.kpjunaid.controller;

import com.kpjunaid.entity.FoodReview;
import com.kpjunaid.entity.ReviewComment;
import com.kpjunaid.repository.FoodReviewRepository;
import com.kpjunaid.repository.ReviewCommentRepository;
import com.kpjunaid.util.FileNamingUtil;
import com.kpjunaid.util.FileUploadUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class FoodReviewController {
    private final FoodReviewRepository foodReviewRepository;
    private final ReviewCommentRepository reviewCommentRepository;
    private final FileNamingUtil fileNamingUtil;
    private final FileUploadUtil fileUploadUtil;
    private final Environment environment;

    @GetMapping
    public ResponseEntity<List<FoodReview>> getAllReviews(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "cuisine", required = false) String cuisine,
            @RequestParam(value = "minRating", required = false) Integer minRating,
            @RequestParam(value = "favoritesOnly", required = false, defaultValue = "false") Boolean favoritesOnly,
            @RequestParam(value = "sort", required = false, defaultValue = "newest") String sort) {

        List<FoodReview> reviews = foodReviewRepository.findAllByOrderByCreatedAtDesc();

        if (StringUtils.hasText(search)) {
            String query = search.trim().toLowerCase();
            reviews = reviews.stream()
                    .filter(r -> containsIgnoreCase(r.getDishName(), query)
                            || containsIgnoreCase(r.getRestaurantName(), query)
                            || containsIgnoreCase(r.getLocation(), query)
                            || containsIgnoreCase(r.getCuisine(), query)
                            || containsIgnoreCase(r.getReviewText(), query))
                    .collect(Collectors.toList());
        }

        if (StringUtils.hasText(cuisine) && !"All".equalsIgnoreCase(cuisine)) {
            String targetCuisine = cuisine.trim();
            reviews = reviews.stream()
                    .filter(r -> r.getCuisine() != null && r.getCuisine().equalsIgnoreCase(targetCuisine))
                    .collect(Collectors.toList());
        }

        if (minRating != null && minRating > 0) {
            reviews = reviews.stream()
                    .filter(r -> r.getRating() != null && r.getRating() >= minRating)
                    .collect(Collectors.toList());
        }

        if (Boolean.TRUE.equals(favoritesOnly)) {
            reviews = reviews.stream()
                    .filter(r -> Boolean.TRUE.equals(r.getIsFavorite()))
                    .collect(Collectors.toList());
        }

        if ("highest".equalsIgnoreCase(sort)) {
            reviews.sort(Comparator.comparing(FoodReview::getRating, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(FoodReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        } else if ("likes".equalsIgnoreCase(sort)) {
            reviews.sort(Comparator.comparing(FoodReview::getLikeCount, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(FoodReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        } else {
            reviews.sort(Comparator.comparing(FoodReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        }

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getReviewStats() {
        List<FoodReview> reviews = foodReviewRepository.findAll();
        int totalReviews = reviews.size();
        double avgRating = reviews.stream()
                .filter(r -> r.getRating() != null)
                .mapToInt(FoodReview::getRating)
                .average()
                .orElse(0.0);
        int totalLikes = reviews.stream()
                .filter(r -> r.getLikeCount() != null)
                .mapToInt(FoodReview::getLikeCount)
                .sum();
        long favoriteCount = reviews.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsFavorite()))
                .count();

        String topCuisine = reviews.stream()
                .filter(r -> StringUtils.hasText(r.getCuisine()))
                .collect(Collectors.groupingBy(FoodReview::getCuisine, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("—");

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalReviews", totalReviews);
        stats.put("averageRating", Math.round(avgRating * 10.0) / 10.0);
        stats.put("totalLikes", totalLikes);
        stats.put("favoriteCount", favoriteCount);
        stats.put("topCuisine", topCuisine);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodReview> getReviewById(@PathVariable("id") Long id) {
        FoodReview review = foodReviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food review not found"));
        return ResponseEntity.ok(review);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FoodReview> createReview(
            @RequestParam("dishName") String dishName,
            @RequestParam("restaurantName") String restaurantName,
            @RequestParam(value = "location", required = false, defaultValue = "") String location,
            @RequestParam(value = "cuisine", required = false, defaultValue = "Other") String cuisine,
            @RequestParam(value = "priceRange", required = false, defaultValue = "$$") String priceRange,
            @RequestParam("rating") Integer rating,
            @RequestParam(value = "reviewText", required = false, defaultValue = "") String reviewText,
            @RequestParam(value = "visitedDate", required = false, defaultValue = "") String visitedDate,
            @RequestParam(value = "imageUrl", required = false, defaultValue = "") String imageUrl,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        if (!StringUtils.hasText(dishName) || !StringUtils.hasText(restaurantName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dish name and restaurant name are required");
        }

        int clampedRating = Math.max(1, Math.min(5, rating != null ? rating : 5));
        String resolvedImageUrl = saveUploadedImageOrFallback(image, imageUrl);
        Date now = new Date();

        FoodReview review = FoodReview.builder()
                .dishName(dishName.trim())
                .restaurantName(restaurantName.trim())
                .location(location != null ? location.trim() : "")
                .cuisine(StringUtils.hasText(cuisine) ? cuisine.trim() : "Other")
                .priceRange(StringUtils.hasText(priceRange) ? priceRange.trim() : "$$")
                .rating(clampedRating)
                .reviewText(reviewText != null ? reviewText.trim() : "")
                .visitedDate(visitedDate != null ? visitedDate.trim() : "")
                .imageUrl(resolvedImageUrl)
                .likeCount(0)
                .isFavorite(false)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return new ResponseEntity<>(foodReviewRepository.save(review), HttpStatus.CREATED);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FoodReview> updateReview(
            @PathVariable("id") Long id,
            @RequestParam("dishName") String dishName,
            @RequestParam("restaurantName") String restaurantName,
            @RequestParam(value = "location", required = false, defaultValue = "") String location,
            @RequestParam(value = "cuisine", required = false, defaultValue = "Other") String cuisine,
            @RequestParam(value = "priceRange", required = false, defaultValue = "$$") String priceRange,
            @RequestParam("rating") Integer rating,
            @RequestParam(value = "reviewText", required = false, defaultValue = "") String reviewText,
            @RequestParam(value = "visitedDate", required = false, defaultValue = "") String visitedDate,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        FoodReview existing = foodReviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food review not found"));

        if (!StringUtils.hasText(dishName) || !StringUtils.hasText(restaurantName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dish name and restaurant name are required");
        }

        existing.setDishName(dishName.trim());
        existing.setRestaurantName(restaurantName.trim());
        existing.setLocation(location != null ? location.trim() : "");
        existing.setCuisine(StringUtils.hasText(cuisine) ? cuisine.trim() : "Other");
        existing.setPriceRange(StringUtils.hasText(priceRange) ? priceRange.trim() : "$$");
        existing.setRating(Math.max(1, Math.min(5, rating != null ? rating : 5)));
        existing.setReviewText(reviewText != null ? reviewText.trim() : "");
        existing.setVisitedDate(visitedDate != null ? visitedDate.trim() : "");
        existing.setUpdatedAt(new Date());

        if (image != null && !image.isEmpty()) {
            existing.setImageUrl(saveUploadedImageOrFallback(image, existing.getImageUrl()));
        } else if (imageUrl != null) {
            existing.setImageUrl(imageUrl.trim());
        }

        return ResponseEntity.ok(foodReviewRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable("id") Long id) {
        FoodReview existing = foodReviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food review not found"));
        foodReviewRepository.delete(existing);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<FoodReview> likeReview(@PathVariable("id") Long id) {
        FoodReview review = foodReviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food review not found"));
        review.setLikeCount((review.getLikeCount() != null ? review.getLikeCount() : 0) + 1);
        return ResponseEntity.ok(foodReviewRepository.save(review));
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<FoodReview> toggleFavorite(@PathVariable("id") Long id) {
        FoodReview review = foodReviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food review not found"));
        review.setIsFavorite(!Boolean.TRUE.equals(review.getIsFavorite()));
        return ResponseEntity.ok(foodReviewRepository.save(review));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<ReviewComment> addComment(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> payload) {
        FoodReview review = foodReviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food review not found"));

        String content = payload.get("content");
        if (!StringUtils.hasText(content)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment content is required");
        }

        String authorName = StringUtils.hasText(payload.get("authorName"))
                ? payload.get("authorName").trim()
                : "Admin";

        ReviewComment comment = ReviewComment.builder()
                .authorName(authorName)
                .content(content.trim())
                .createdAt(new Date())
                .review(review)
                .build();

        return new ResponseEntity<>(reviewCommentRepository.save(comment), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId) {
        ReviewComment comment = reviewCommentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
        if (!comment.getReview().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment does not belong to this review");
        }
        reviewCommentRepository.delete(comment);
        return ResponseEntity.noContent().build();
    }

    private String saveUploadedImageOrFallback(MultipartFile image, String fallbackUrl) {
        if (image != null && !image.isEmpty()) {
            try {
                String uploadDir = environment.getProperty("upload.review.images", "uploads/reviews");
                String fileName = fileNamingUtil.nameFile(image);
                fileUploadUtil.saveNewFile(uploadDir, fileName, image);
                String backendRoot = environment.getProperty("app.root.backend", "http://localhost:8080");
                return backendRoot + "/" + uploadDir + "/" + fileName;
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload review photo");
            }
        }
        return fallbackUrl != null ? fallbackUrl.trim() : "";
    }

    private boolean containsIgnoreCase(String field, String query) {
        return field != null && field.toLowerCase().contains(query);
    }
}
