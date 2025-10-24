package com.example.videorental.config;

import com.example.videorental.model.Role;
import com.example.videorental.model.User;
import com.example.videorental.model.Video;
import com.example.videorental.repository.UserRepository;
import com.example.videorental.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Creates default admin and sample videos.
 */
@Configuration
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User u = new User();
            u.setEmail("admin@example.com");
            u.setPassword(passwordEncoder.encode("adminpass"));
            u.setFirstName("Admin");
            u.setLastName("User");
            u.setRole(Role.ROLE_ADMIN);
            userRepository.save(u);
            System.out.println("Created default admin: admin@example.com / adminpass");
        }
        if (videoRepository.count() == 0) {
            Video v1 = new Video(); v1.setTitle("Inception"); v1.setDirector("Christopher Nolan"); v1.setGenre("Sci-Fi"); v1.setAvailable(true); videoRepository.save(v1);
            Video v2 = new Video(); v2.setTitle("The Matrix"); v2.setDirector("Wachowskis"); v2.setGenre("Sci-Fi"); v2.setAvailable(true); videoRepository.save(v2);
            System.out.println("Created sample videos");
        }
    }
}
