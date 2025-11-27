package com.example.ticketmanager.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TicketForm {
    @NotBlank(message = "Title is required")
    @Size(max = 160, message = "Title must be at most 160 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must be at most 5000 characters")
    private String description;
    
    @NotNull(message = "Priority is required")
    private String priority;
    
    // NEW: optional, durata SLA in minute; daca e null nu schimbam sla_due_at
    private Integer slaMinutes;
    
    // NEW: optional, ID-ul utilizatorului căruia i se asignează ticket-ul
    private Long assignedToId;
    
    // Constructors
    public TicketForm() {}
    
    public TicketForm(String title, String description, String priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
    }
    
    public TicketForm(String title, String description, String priority, Integer slaMinutes) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.slaMinutes = slaMinutes;
    }
    
    public TicketForm(String title, String description, String priority, Integer slaMinutes, Long assignedToId) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.slaMinutes = slaMinutes;
        this.assignedToId = assignedToId;
    }
    
    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    
    public Integer getSlaMinutes() { return slaMinutes; }
    public void setSlaMinutes(Integer slaMinutes) { this.slaMinutes = slaMinutes; }
    
    public Long getAssignedToId() { return assignedToId; }
    public void setAssignedToId(Long assignedToId) { this.assignedToId = assignedToId; }
}
