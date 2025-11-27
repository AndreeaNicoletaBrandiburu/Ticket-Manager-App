package com.example.ticketmanager.user;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable=false, length=100)
  private String name;

  @Column(nullable=false, unique=true, length=150)
  private String email;

  @Column(name="password_hash", nullable=false, length=100)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable=false, length=20)
  private Role role;

  @Column(name="created_at", nullable=false)
  private Instant createdAt = Instant.now();

  @Column(nullable=false)
  private boolean enabled = true;

  @Column(nullable=false)
  private boolean locked = false;

  @Column(name="last_login_at")
  private Instant lastLoginAt;

  // Getters and Setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }

  public String getPasswordHash() { return passwordHash; }
  public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

  public Role getRole() { return role; }
  public void setRole(Role role) { this.role = role; }

  public Instant getCreatedAt() { return createdAt; }
  public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

  public boolean isEnabled() { return enabled; }
  public void setEnabled(boolean enabled) { this.enabled = enabled; }

  public boolean isLocked() { return locked; }
  public void setLocked(boolean locked) { this.locked = locked; }

  public Instant getLastLoginAt() { return lastLoginAt; }
  public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}
