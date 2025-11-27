package com.example.ticketmanager.user;

import com.example.ticketmanager.auth.RegisterForm;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmailIgnoreCase(email);
    }

    public void registerEndUser(RegisterForm f) {
        User u = new User();
        u.setEmail(f.email().toLowerCase());
        u.setName(f.name());
        u.setRole(Role.END_USER);
        u.setEnabled(true);   // => pentru MVP nu blocăm până la email-verify
        u.setLocked(false);
        u.setPasswordHash(passwordEncoder.encode(f.password()));
        userRepository.save(u);
    }

    public void onSuccessfulLogin(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setLastLoginAt(Instant.now());
            userRepository.save(user);
        });
    }

    public List<User> searchUsers(String q) {
        if (q == null || q.isBlank()) {
            return userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        }
        return userRepository.search(q.toLowerCase());
    }

    public void changeRole(Long id, Role role) {
        User u = userRepository.findById(id).orElseThrow();
        u.setRole(role);
        userRepository.save(u);
    }

    public void toggleEnabled(Long id) {
        User u = userRepository.findById(id).orElseThrow();
        u.setEnabled(!u.isEnabled());
        userRepository.save(u);
    }
}
