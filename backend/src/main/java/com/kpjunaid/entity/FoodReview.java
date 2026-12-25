package com.kpjunaid.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "food_reviews")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String dishName;

    @Column(nullable = false, length = 160)
    private String restaurantName;

    @Column(length = 160)
    private String location;

    @Column(nullable = false, length = 80)
    private String cuisine;

    @Column(nullable = false, length = 10)
    private String priceRange;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 3000)
    private String reviewText;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private Integer likeCount;

    @Column(nullable = false)
    private Boolean isFavorite;

    @Column(length = 30)
    private String visitedDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @OneToMany(mappedBy = "review", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("createdAt DESC")
    @Builder.Default
    private List<ReviewComment> comments = new ArrayList<>();
}
