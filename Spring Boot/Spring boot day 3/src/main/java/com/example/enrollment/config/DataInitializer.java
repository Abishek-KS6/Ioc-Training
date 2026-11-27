package com.example.enrollment.config;

import com.example.enrollment.model.Course;
import com.example.enrollment.model.Role;
import com.example.enrollment.model.User;
import com.example.enrollment.repository.CourseRepository;
import com.example.enrollment.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CourseRepository courseRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(new User(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "System Administrator",
                    Role.ROLE_ADMIN
            ));
        }

        if (!userRepository.existsByUsername("student")) {
            userRepository.save(new User(
                    "student",
                    passwordEncoder.encode("student123"),
                    "Demo Student",
                    Role.ROLE_STUDENT
            ));
        }

        if (courseRepository.count() == 0) {
            courseRepository.saveAll(List.of(
                    new Course("CS101", "Introduction to Computer Science", "Dr. Alan Turing", 4, 30),
                    new Course("CS202", "Data Structures & Algorithms", "Dr. Grace Hopper", 4, 25),
                    new Course("DB301", "Database Management Systems", "Prof. Edgar Codd", 3, 20),
                    new Course("WEB110", "Modern Web Development", "Prof. Tim Berners-Lee", 3, 35)
            ));
        }
    }
}
