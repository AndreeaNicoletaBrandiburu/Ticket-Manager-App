package com.example.ticketmanager.api;

import com.example.ticketmanager.user.User;
import com.example.ticketmanager.user.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class TestController {
  
  private final UserRepository userRepository;
  
  public TestController(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @GetMapping("/hello")
  public String hello() {
    return "Hello from TicketManager API!";
  }
  
  @GetMapping("/users")
  public List<UserInfo> getUsers() {
    List<User> users = userRepository.findAll();
    return users.stream()
        .map(user -> new UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole().name()))
        .collect(Collectors.toList());
  }
  
  public record UserInfo(Long id, String name, String email, String role) {}
}
