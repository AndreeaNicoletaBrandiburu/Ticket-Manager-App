package com.example.ticketmanager.auth;

import com.example.ticketmanager.user.UserRepository;
import com.example.ticketmanager.notify.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class PasswordResetService {
  private final PasswordResetTokenRepository tokens;
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final EmailService emailService;
  private final Logger log = LoggerFactory.getLogger(getClass());

  public PasswordResetService(PasswordResetTokenRepository t, UserRepository u, PasswordEncoder e, EmailService emailService) {
    this.tokens = t;
    this.users = u;
    this.encoder = e;
    this.emailService = emailService;
  }

  @Transactional
  public void request(String email, String baseUrl) {
    var user = users.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new IllegalArgumentException("Email inexistent"));
    
    tokens.markAllTokensAsUsedForUser(user.getId());
    
    var token = UUID.randomUUID().toString().replace("-", "");
    var prt = new PasswordResetToken(user, token, Instant.now().plus(Duration.ofMinutes(30)));
    tokens.save(prt);
    
    emailService.sendPasswordReset(user.getEmail(), token);
    log.info("Password reset email sent to: {}", email);
  }

  @Transactional
  public void reset(String token, String newPassword) {
    var t = tokens.findByToken(token)
        .orElseThrow(() -> new IllegalArgumentException("Token invalid"));
    if (t.getUsed() || t.getExpiresAt().isBefore(Instant.now())) {
      throw new IllegalStateException("Token expirat sau deja folosit");
    }
    var user = t.getUser();
    user.setPasswordHash(encoder.encode(newPassword));
    t.setUsed(true);
    users.save(user);
    tokens.save(t);
  }

  public static String baseUrlFrom(String requestUrl, String contextPath) {
    return URI.create(requestUrl).resolve(contextPath + "/").toString().replaceAll("/+$", "");
  }
}
