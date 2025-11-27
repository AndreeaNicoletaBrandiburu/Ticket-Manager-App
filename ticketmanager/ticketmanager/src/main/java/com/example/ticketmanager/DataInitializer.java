package com.example.ticketmanager;

import com.example.ticketmanager.user.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
  @Bean
  CommandLineRunner initUsers(UserRepository repo, PasswordEncoder pe) {
    return args -> {
      System.out.println("DataInitializer: Checking if users exist...");
      System.out.println("DataInitializer: Current user count: " + repo.count());
      if (repo.count() == 0) {
        System.out.println("DataInitializer: Creating initial users...");
        User admin = new User();
        admin.setName("Admin");
        admin.setEmail("admin@tm.local");
        String adminPassword = pe.encode("password");
        System.out.println("DataInitializer: Admin password hash: " + adminPassword);
        admin.setPasswordHash(adminPassword);
        admin.setRole(Role.ADMIN);

        User agent = new User();
        agent.setName("Agent Ion");
        agent.setEmail("agent@tm.local");
        agent.setPasswordHash(pe.encode("password"));
        agent.setRole(Role.AGENT);

        User end = new User();
        end.setName("Ana");
        end.setEmail("ana@tm.local");
        end.setPasswordHash(pe.encode("password"));
        end.setRole(Role.END_USER);

        repo.save(admin);
        repo.save(agent);
        repo.save(end);
        System.out.println("DataInitializer: Created 3 users successfully!");
      } else {
        System.out.println("DataInitializer: Users already exist, skipping creation.");
      }
    };
  }
}
