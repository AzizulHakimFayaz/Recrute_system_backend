package com.smartrecrute.system.config;

import com.smartrecrute.system.model.User;
import com.smartrecrute.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create a demo HR user if they don't exist
        if (!userRepository.existsByEmail("hr@smartrecrute.com")) {
            userRepository.save(User.builder()
                    .fullName("Alice HR Manager")
                    .email("hr@smartrecrute.com")
                    .password(passwordEncoder.encode("password123"))
                    .role("HR")
                    .build());
            System.out.println("==========================================================");
            System.out.println("✅ Created demo HR user: hr@smartrecrute.com / password123");
        }

        // Create a demo APPLICANT user if they don't exist
        if (!userRepository.existsByEmail("applicant@smartrecrute.com")) {
            userRepository.save(User.builder()
                    .fullName("Bob Applicant")
                    .email("applicant@smartrecrute.com")
                    .password(passwordEncoder.encode("password123"))
                    .role("APPLICANT")
                    .build());
            System.out.println("✅ Created demo APPLICANT user: applicant@smartrecrute.com / password123");
            System.out.println("==========================================================");
        }
    }
}
