package com.oscar.ecommerce.config;

import java.util.*;
import java.util.stream.IntStream;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.javafaker.Faker;
import com.oscar.ecommerce.model.Rating;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.RatingRepository;
import com.oscar.ecommerce.repository.StockRepository;
import com.oscar.ecommerce.repository.UserRepository;
import com.oscar.ecommerce.types.Category;
import com.oscar.ecommerce.util.PasswordUtil;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner runSeeder(
            UserRepository userRepo,
            StockRepository stockRepo,
            RatingRepository ratingRepo
    ) {
        return args -> {

            

            System.out.println("🔧 DataSeeder starting...");

            // Only run if empty (safer for dev)
            if (true) {
                System.out.println("⏩ Database already seeded. Skipping.");
                return;
            }

            Faker faker = new Faker();
            Random rand = new Random();

            // --- CREATE 4 STOCK OWNER USERS ---
            List<User> stockOwners = new ArrayList<>();

            for (int i = 1; i <= 4; i++) {
                User u = new User(
                        "user" + i + "@example.com",  // email
                        "user" + i,                   // username
                        PasswordUtil.hash("password")
                );
                stockOwners.add(userRepo.save(u));
            }

            System.out.println("👤 Created " + stockOwners.size() + " stock owner users.");

            // --- CREATE 40 STOCKS WITH RANDOM USER ASSIGNMENT ---
            List<Stock> stocksToSave = new ArrayList<>();

            // Create list with 10 entries per user, then shuffle
            List<User> userAssignments = new ArrayList<>();
            for (User u : stockOwners) {
                for (int i = 0; i < 10; i++) {
                    userAssignments.add(u);
                }
            }
            Collections.shuffle(userAssignments);

            for (int i = 0; i < 40; i++) {
                String productName = faker.commerce().productName();
                Category category = Category.values()[rand.nextInt(Category.values().length)];

                // Generate 1-5 images randomly
                int imageCount = 1 + rand.nextInt(5); // 1, 2, 3, 4, or 5
                List<String> images = new ArrayList<>();
                for (int j = 0; j < imageCount; j++) {
                    images.add("https://picsum.photos/id/" + rand.nextInt(200) + "/400/400");
                }

                // Generate 2-4 sentence description
                int sentenceCount = 2 + rand.nextInt(3); // 2, 3, or 4
                String description = String.join(" ",
                        IntStream.range(0, sentenceCount)
                                .mapToObj(j -> faker.lorem().sentence())
                                .toArray(String[]::new)
                );

                Stock s = new Stock(
                        productName,
                        category,
                        userAssignments.get(i), // Random owner from shuffled list
                        images,
                        description,
                        Double.parseDouble(faker.commerce().price())
                );

                stocksToSave.add(s);
            }

            stocksToSave = stockRepo.saveAll(stocksToSave);
            System.out.println("📦 Created " + stocksToSave.size() + " products (10 per owner, randomly mixed).");

            // --- CREATE 20 REVIEWER USERS ---
            List<User> reviewers = new ArrayList<>();
            for (int i = 1; i <= 20; i++) {
                User reviewer = new User(
                        "reviewer" + i + "@example.com",
                        "reviewer" + i,
                        PasswordUtil.hash("password")
                );
                reviewers.add(userRepo.save(reviewer));
            }

            System.out.println("👥 Created " + reviewers.size() + " reviewer users.");

            // Full list of raters: 4 owners + 20 reviewers = 24 distinct users
            List<User> raters = new ArrayList<>(stockOwners);
            raters.addAll(reviewers);

            // --- CREATE 4-20 RATINGS PER PRODUCT FROM DIFFERENT USERS ---
            List<Rating> ratingsToSave = new ArrayList<>();
            int totalRatings = 0;

            for (Stock product : stocksToSave) {
                // Random number of ratings between 4 and 20 (inclusive)
                int ratingsCount = 4 + rand.nextInt(17); // 4 to 20
                totalRatings += ratingsCount;

                // Shuffle raters and pick the first N (ensures unique raters per product)
                Collections.shuffle(raters);

                // Create the ratings from unique users
                for (int i = 0; i < ratingsCount; i++) {
                    User rater = raters.get(i);

                    int stars = 1 + rand.nextInt(5); // 1-5 stars
                    String reviewText = faker.lorem().sentence(2 + rand.nextInt(3)); // 2–4 sentences

                    Rating rating = new Rating(
                            product,
                            rater,
                            stars,
                            reviewText
                    );

                    ratingsToSave.add(rating);
                }
            }

            ratingRepo.saveAll(ratingsToSave);
            System.out.println("⭐ Created " + totalRatings + " ratings (4-20 per product, randomly distributed).");

            System.out.println("✅ Seeding complete!");
        };
    }
}