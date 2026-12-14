package com.kpjunaid.config;

import com.kpjunaid.entity.FoodReview;
import com.kpjunaid.entity.ReviewComment;
import com.kpjunaid.entity.User;
import com.kpjunaid.enumeration.Role;
import com.kpjunaid.repository.FoodReviewRepository;
import com.kpjunaid.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final FoodReviewRepository foodReviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEnabled(true);
            admin.setRole(Role.ROLE_ADMIN.name());
            userRepository.save(admin);
        }

        if (foodReviewRepository.count() == 0) {
            seedStarterReviews();
        }
    }

    private void seedStarterReviews() {
        long now = System.currentTimeMillis();
        long day = 86_400_000L;

        List<FoodReview> starterReviews = List.of(
                createReview(
                        "Double Truffle Smash Burger",
                        "Ember & Oak Kitchen",
                        "Colombo 07",
                        "Burgers",
                        "$$",
                        5,
                        "Crispy lace-edged smashed beef patties with melted aged cheddar, sweet caramelized onions, and fragrant black truffle aioli on a butter-toasted brioche bun. Every bite stays juicy without getting soggy.",
                        "/assets/images/food/burger.jpg",
                        24,
                        true,
                        "2026-12-12",
                        new Date(now - day),
                        "Ask for extra truffle dip on the side for the fries!"
                ),
                createReview(
                        "Spicy Chicken Cheese Kottu",
                        "Ceylon Spice House",
                        "Mount Lavinia",
                        "Sri Lankan",
                        "$",
                        5,
                        "Authentic rhythm-chopped godamba roti packed with smoky roast chicken, fiery green chilies, curry leaves, and creamy cheddar melted straight on the iron griddle. Served piping hot with rich red chicken gravy.",
                        "/assets/images/food/kottu.jpg",
                        31,
                        true,
                        "2026-12-10",
                        new Date(now - 2 * day),
                        "Portion is huge — easily enough to share between two people."
                ),
                createReview(
                        "Wood-Fired Neapolitan Margherita",
                        "Forno Antico Pizzeria",
                        "Galle Fort",
                        "Pizza",
                        "$$",
                        5,
                        "Blistered 48-hour fermented sourdough crust baked in a scorching oak-fired oven. Sweet San Marzano tomatoes, creamy fior di latte mozzarella, and fragrant torn basil finished with cold-pressed olive oil.",
                        "/assets/images/food/pizza.jpg",
                        19,
                        true,
                        "2026-12-08",
                        new Date(now - 3 * day),
                        "Best eaten right out of the oven at the counter seats."
                ),
                createReview(
                        "Rich Tonkotsu Chashu Ramen",
                        "Kuro Noodle Bar",
                        "Colombo 03",
                        "Japanese",
                        "$$$",
                        4,
                        "Velvety 14-hour simmered pork bone broth paired with springy house-made noodles, melt-in-your-mouth torched chashu slices, and a perfectly jammy soy-marinated soft-boiled egg.",
                        "/assets/images/food/ramen.jpg",
                        16,
                        false,
                        "2026-12-05",
                        new Date(now - 5 * day),
                        "Adding a spoon of their house garlic chili oil takes it to a 5/5."
                ),
                createReview(
                        "Wild Mushroom Truffle Tagliatelle",
                        "Trattoria Verde",
                        "Bambalapitiya",
                        "Italian",
                        "$$$",
                        4,
                        "Silky fresh egg ribbons tossed with golden seared porcini and cremini mushrooms, roasted garlic cream, cracked black pepper, and generous shavings of 24-month Parmigiano-Reggiano.",
                        "/assets/images/food/pasta.jpg",
                        12,
                        false,
                        "2026-12-03",
                        new Date(now - 7 * day),
                        null
                ),
                createReview(
                        "Belgian Dark Chocolate Berry Waffle",
                        "Sugar & Crumb Cafe",
                        "Nawala",
                        "Desserts",
                        "$$",
                        5,
                        "Feather-light yet crisp golden Belgian waffle generously drizzled with warm 70% dark chocolate ganache, fresh strawberries, blueberries, and a velvety scoop of Madagascar vanilla bean gelato.",
                        "/assets/images/food/waffle.jpg",
                        22,
                        true,
                        "2026-12-01",
                        new Date(now - 9 * day),
                        "Pairs wonderfully with a double shot iced americano."
                )
        );

        foodReviewRepository.saveAll(starterReviews);
    }

    private FoodReview createReview(
            String dishName,
            String restaurantName,
            String location,
            String cuisine,
            String priceRange,
            int rating,
            String reviewText,
            String imageUrl,
            int likeCount,
            boolean isFavorite,
            String visitedDate,
            Date createdAt,
            String initialNote) {

        FoodReview review = FoodReview.builder()
                .dishName(dishName)
                .restaurantName(restaurantName)
                .location(location)
                .cuisine(cuisine)
                .priceRange(priceRange)
                .rating(rating)
                .reviewText(reviewText)
                .imageUrl(imageUrl)
                .likeCount(likeCount)
                .isFavorite(isFavorite)
                .visitedDate(visitedDate)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .comments(new ArrayList<>())
                .build();

        if (initialNote != null) {
            ReviewComment comment = ReviewComment.builder()
                    .authorName("Admin")
                    .content(initialNote)
                    .createdAt(createdAt)
                    .review(review)
                    .build();
            review.getComments().add(comment);
        }

        return review;
    }
}
