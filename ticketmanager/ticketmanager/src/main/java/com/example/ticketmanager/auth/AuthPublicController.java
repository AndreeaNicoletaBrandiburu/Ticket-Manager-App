package com.example.ticketmanager.auth;

import com.example.ticketmanager.user.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@Controller
public class AuthPublicController {
    private final UserService userService;
    private final PasswordResetService resetService;

    public AuthPublicController(UserService userService, PasswordResetService resetService) {
        this.userService = userService;
        this.resetService = resetService;
    }

    @GetMapping("/register")
    public String registerForm(Model m) {
        m.addAttribute("form", new RegisterForm("", "", "", ""));
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("form") RegisterForm f, BindingResult br, RedirectAttributes ra) {
        if (!f.password().equals(f.confirmPassword())) {
            br.rejectValue("confirmPassword", "match", "Passwords do not match");
        }
        if (userService.existsByEmail(f.email())) {
            br.rejectValue("email", "exists", "Email already in use");
        }
        if (br.hasErrors()) {
            return "auth/register";
        }
        userService.registerEndUser(f);
        ra.addFlashAttribute("toast_success", "Account created. You can now log in.");
        return "redirect:/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotSubmit(@RequestParam String email, HttpServletRequest req, RedirectAttributes ra) {
        try {
            var baseUrl = PasswordResetService.baseUrlFrom(req.getRequestURL().toString(), req.getContextPath());
            resetService.request(email, baseUrl);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(getClass()).warn("Forgot-password failed for email: " + email, e);
        }
        ra.addFlashAttribute("toastSuccess", "If the address exists, we have sent you a reset link. Check your email or console for the link.");
        return "redirect:/login";
    }

    @GetMapping("/reset-password/{token}")
    public String resetPage(@PathVariable String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password/{token}")
    public String resetSubmit(@PathVariable String token,
                              @RequestParam String password,
                              @RequestParam String confirm,
                              RedirectAttributes ra) {
        if (!password.equals(confirm) || password.length() < 8) {
            ra.addFlashAttribute("toastError", "Passwords do not match or are too short (min. 8).");
            return "redirect:/reset-password/" + token;
        }
        try {
            resetService.reset(token, password);
            ra.addFlashAttribute("toastSuccess", "Password has been reset. You can now log in.");
            return "redirect:/login";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("toastError", "Invalid or expired link. Please request a new one.");
            return "redirect:/forgot-password";
        }
    }
}
