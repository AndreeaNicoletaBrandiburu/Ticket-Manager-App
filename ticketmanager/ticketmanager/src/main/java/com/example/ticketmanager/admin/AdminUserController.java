package com.example.ticketmanager.admin;

import com.example.ticketmanager.user.Role;
import com.example.ticketmanager.user.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam Optional<String> q, Model m) {
        m.addAttribute("users", userService.searchUsers(q.orElse("")));
        m.addAttribute("query", q.orElse(""));
        m.addAttribute("roles", List.of(Role.END_USER, Role.AGENT, Role.ADMIN));
        return "admin/users";
    }

    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role, RedirectAttributes ra) {
        userService.changeRole(id, role);
        ra.addFlashAttribute("toast_success", "Rol actualizat");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggleEnabled(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleEnabled(id);
        ra.addFlashAttribute("toast_success", "Status activ actualizat");
        return "redirect:/admin/users";
    }
}
