package com.example.crm.config;

import com.example.crm.model.*;
import com.example.crm.repository.CustomerRepository;
import com.example.crm.repository.InteractionRepository;
import com.example.crm.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final InteractionRepository interactionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           InteractionRepository interactionRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.interactionRepository = interactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        User admin = userRepository.findByUsername("admin").orElseGet(() ->
                userRepository.save(new User(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "CRM Administrator",
                        Role.ROLE_ADMIN
                ))
        );

        User agent = userRepository.findByUsername("agent").orElseGet(() ->
                userRepository.save(new User(
                        "agent",
                        passwordEncoder.encode("agent123"),
                        "Alex Morgan (Sales Agent)",
                        Role.ROLE_AGENT
                ))
        );

        if (customerRepository.count() == 0) {
            Customer c1 = customerRepository.save(new Customer(
                    "Sarah Connor", "sarah@cyberdyne.io", "+1-555-0101", "Cyberdyne Systems", CustomerStatus.ACTIVE, agent));
            Customer c2 = customerRepository.save(new Customer(
                    "Tony Stark", "tony@starkindustries.com", "+1-555-0102", "Stark Industries", CustomerStatus.PROSPECT, agent));
            Customer c3 = customerRepository.save(new Customer(
                    "Bruce Wayne", "bruce@waynecorp.com", "+1-555-0103", "Wayne Enterprises", CustomerStatus.LEAD, admin));
            Customer c4 = customerRepository.save(new Customer(
                    "Peter Gibbons", "peter@initech.com", "+1-555-0104", "Initech", CustomerStatus.INACTIVE, agent));

            interactionRepository.saveAll(List.of(
                    new Interaction(c1, agent, InteractionType.CALL, "Completed onboarding call and confirmed annual license."),
                    new Interaction(c2, agent, InteractionType.MEETING, "Demoed enterprise CRM analytics dashboard."),
                    new Interaction(c3, admin, InteractionType.EMAIL, "Sent initial pricing proposal and SLA terms.")
            ));
        }
    }
}
