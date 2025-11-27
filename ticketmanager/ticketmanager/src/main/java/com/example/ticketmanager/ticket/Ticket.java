package com.example.ticketmanager.ticket;

import com.example.ticketmanager.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tickets")
public class Ticket {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable=false, length=200)
  private String title;

  @Column(nullable=false, columnDefinition = "text")
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable=false, length=20)
  private TicketStatus status = TicketStatus.OPEN;

  @Column(nullable=false, length=20)
  private String priority; // LOW, MEDIUM, HIGH, URGENT

  @ManyToOne(optional=false) @JoinColumn(name="created_by")
  private User createdBy;

  @ManyToOne @JoinColumn(name="assigned_to")
  private User assignedTo;

  @Column(name="created_at", nullable=false)
  private Instant createdAt = Instant.now();

  @Column(name="updated_at", nullable=false)
  private Instant updatedAt = Instant.now();

  // SLA: termenul limită al tichetului
  @Column(name = "sla_due_at")
  private Instant slaDueAt;

  // getters & setters
  public Long getId() { return id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public TicketStatus getStatus() { return status; }
  public void setStatus(TicketStatus status) { this.status = status; }
  public String getPriority() { return priority; }
  public void setPriority(String priority) { this.priority = priority; }
  public User getCreatedBy() { return createdBy; }
  public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
  public User getAssignedTo() { return assignedTo; }
  public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; }
  public Instant getCreatedAt() { return createdAt; }
  public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
  public Instant getSlaDueAt() { return slaDueAt; }
  public void setSlaDueAt(Instant slaDueAt) { this.slaDueAt = slaDueAt; }
}
