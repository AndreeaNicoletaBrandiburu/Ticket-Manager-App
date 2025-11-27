package com.example.ticketmanager.web;

import com.example.ticketmanager.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class UserInfoAdvice {

  private final UserRepository users;

  public UserInfoAdvice(UserRepository users) {
    this.users = users;
  }

  @ModelAttribute
  public void addUserInfo(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
      users.findByEmail(auth.getName()).ifPresent(u -> {
        model.addAttribute("username", u.getEmail());
        model.addAttribute("role", u.getRole().name()); // END_USER / AGENT / ADMIN
      });
    }
  }
}
