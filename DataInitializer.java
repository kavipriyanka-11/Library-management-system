package com.kavipriyanka.library.config;

import com.kavipriyanka.library.entity.Book;
import com.kavipriyanka.library.entity.Role;
import com.kavipriyanka.library.entity.User;
import com.kavipriyanka.library.repository.BookRepository;
import com.kavipriyanka.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds a default admin account and a few sample books on first start.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               BookRepository bookRepository,
                               PasswordEncoder passwordEncoder,
                               @Value("${app.admin.name}") String adminName,
                               @Value("${app.admin.email}") String adminEmail,
                               @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            if (!userRepository.existsByEmail(adminEmail)) {
                userRepository.save(new User(null, adminName, adminEmail,
                        passwordEncoder.encode(adminPassword), Role.ADMIN));
            }

            if (bookRepository.count() == 0) {
                bookRepository.save(new Book(null, "Clean Code", "Robert C. Martin", "9780132350884", 3, 3));
                bookRepository.save(new Book(null, "Effective Java", "Joshua Bloch", "9780134685991", 2, 2));
                bookRepository.save(new Book(null, "Head First Java", "Kathy Sierra", "9780596009205", 4, 4));
                bookRepository.save(new Book(null, "Spring in Action", "Craig Walls", "9781617294945", 2, 2));
            }
        };
    }
}
