package com.example.ticketmanager.ticket.dto;

import com.example.ticketmanager.ticket.TicketStatus;
import java.time.Instant;

public record TicketResp(
    Long id, 
    String title, 
    String description,
    TicketStatus status, 
    String priority,
    Instant createdAt,
    Instant updatedAt,
    // Creator info
    String createdByEmail, // email-ul creatorului ticket-ului
    // Assigned user
    String assignedToName, // numele utilizatorului asignat (poate fi null)
    // SLA
    Instant slaDueAt, // poate fi null
    Integer slaMins,  // minute până la termen (negativ = întârziat)
    Boolean slaLate,  // true dacă este depășit
    String slaClass,  // clasa CSS pentru badge (bg-success, bg-danger, bg-secondary)
    String slaText    // textul pentru badge cu iconițe
) {}
