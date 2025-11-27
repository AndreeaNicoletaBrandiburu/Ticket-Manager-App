package com.example.ticketmanager.ticket;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import java.time.Instant;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import com.example.ticketmanager.user.User;
import com.example.ticketmanager.user.UserRepository;
import com.example.ticketmanager.comment.Comment;
import com.example.ticketmanager.comment.CommentRepository;
import com.example.ticketmanager.ticket.dto.TicketResp;
import com.example.ticketmanager.audit.AuditService;
import com.example.ticketmanager.notify.EmailService;

@Service
@Transactional
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final AuditService auditService;
    private final EmailService emailService;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository, CommentRepository commentRepository, AuditService auditService, EmailService emailService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.auditService = auditService;
        this.emailService = emailService;
    }

    public void applyAction(Long id, TicketAction action, String actor) {
        Ticket t = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!t.getStatus().allows(action)) {
            throw new IllegalStateException("Action " + action + " not allowed from " + t.getStatus());
        }

        TicketStatus oldStatus = t.getStatus();
        TicketStatus next = t.getStatus().next(action);
        t.setStatus(next);
        t.setUpdatedAt(Instant.now());
        ticketRepository.save(t);
        
        auditService.logStatusChange(t.getId(), actor, oldStatus.name(), next.name());
        User author = userRepository.findByEmail(actor).orElse(null);
        Comment c = new Comment();
        c.setTicket(t);
        c.setAuthor(author);
        c.setBody(switch (action) {
            case START -> "Ticket started.";
            case RESOLVE -> "Ticket resolved.";
            case CLOSE -> "Ticket closed.";
            case REOPEN -> "Ticket reopened.";
        });
        c.setCreatedAt(Instant.now());
        commentRepository.save(c);
        
        if (next == TicketStatus.CLOSED) {
            var requester = t.getCreatedBy();
            emailService.sendTicketClosed(
                requester.getEmail(),
                t.getId(),
                t.getTitle(),
                t.getDescription()
            );
        }
    }

    public void assignToMe(Long ticketId, String userEmail) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        ticket.setAssignedTo(user);
        ticket.setUpdatedAt(Instant.now());
        ticketRepository.save(ticket);

        Comment c = new Comment();
        c.setTicket(ticket);
        c.setAuthor(user);
        c.setBody("Ticket assigned to " + user.getName());
        c.setCreatedAt(Instant.now());
        commentRepository.save(c);
    }

    public TicketResp enrichSlaFields(Ticket t) {
        var due = t.getSlaDueAt();
        String assignedToName = t.getAssignedTo() != null ? t.getAssignedTo().getName() : null;
        String createdByEmail = t.getCreatedBy() != null ? t.getCreatedBy().getEmail() : null;
        
        String slaClass, slaText;
        
        if (due == null) {
            slaClass = "bg-secondary";
            slaText = "No SLA";
        } else {
            var now = Instant.now();
            int mins = (int) Duration.between(now, due).toMinutes();
            boolean late = mins < 0;
            
            if (late) {
                slaClass = "bg-danger";
                slaText = "⛔ SLA breached (" + Math.abs(mins) + " min late)";
            } else {
                slaClass = "bg-success";
                slaText = "⏳ SLA met (" + mins + " min left)";
            }
        }
        
        return new TicketResp(
            t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getPriority(),
            t.getCreatedAt(), t.getUpdatedAt(), createdByEmail,
            assignedToName, due, null, null, slaClass, slaText
        );
    }
    
    public Instant calcSlaDueAtFromMinutes(Integer slaMinutes) {
        if (slaMinutes == null || slaMinutes <= 0) return null;
        return Instant.now().plus(slaMinutes, ChronoUnit.MINUTES);
    }
    
    public Instant defaultSlaForPriority(String priority) {
        if (priority == null) return null;
        int mins = switch (priority) {
            case "LOW" -> 24 * 60;
            case "MEDIUM" -> 8 * 60;
            case "HIGH" -> 4 * 60;
            case "URGENT" -> 2 * 60;
            default -> 8 * 60;
        };
        return Instant.now().plus(mins, ChronoUnit.MINUTES);
    }
    
    public Instant calculateDueAt(String priority, Instant createdAt) {
        return switch (priority) {
            case "URGENT" -> createdAt.plus(Duration.ofHours(1));
            case "HIGH"   -> createdAt.plus(Duration.ofHours(4));
            case "MEDIUM" -> createdAt.plus(Duration.ofHours(8));
            case "LOW"    -> createdAt.plus(Duration.ofHours(24));
            default       -> null;
        };
    }
    
    public Page<Ticket> searchWithFilters(
            String q,
            TicketStatus status,
            String priority,
            String assigned,
            User currentUser,
            Pageable pageable
    ) {
        return searchTicketsWithFilters(q, status, priority, assigned, currentUser, pageable);
    }

    public List<Ticket> searchTicketsWithFilters(
            String q,
            String status,
            String priority,
            String assigned,
            User currentUser
    ) {
        if (q != null && !q.isBlank()) {
            List<Ticket> tickets = ticketRepository.searchByTitleOrComment(q);
            if (currentUser.getRole() == com.example.ticketmanager.user.Role.END_USER) {
                tickets = tickets.stream()
                    .filter(t -> t.getCreatedBy().getId().equals(currentUser.getId()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            if (status != null && !status.equals("ALL")) {
                try {
                    TicketStatus statusEnum = TicketStatus.valueOf(status);
                    tickets = tickets.stream()
                        .filter(t -> t.getStatus() == statusEnum)
                        .collect(java.util.stream.Collectors.toList());
                } catch (IllegalArgumentException e) {
                }
            }
            
            if (priority != null && !priority.equals("ALL")) {
                tickets = tickets.stream()
                    .filter(t -> priority.equals(t.getPriority()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            if (assigned != null && !assigned.equals("ALL")) {
                if (assigned.equals("Me")) {
                    tickets = tickets.stream()
                        .filter(t -> currentUser.equals(t.getAssignedTo()))
                        .collect(java.util.stream.Collectors.toList());
                } else if (assigned.equals("Unassigned")) {
                    tickets = tickets.stream()
                        .filter(t -> t.getAssignedTo() == null)
                        .collect(java.util.stream.Collectors.toList());
                }
            }
            
            return tickets;
        } else {
            Specification<Ticket> spec = (root, query, cb) -> null;
            if (currentUser.getRole() == com.example.ticketmanager.user.Role.END_USER) {
                spec = spec.and(TicketSpecs.isCreatedBy(currentUser));
            }

            TicketStatus statusEnum = null;
            if (status != null && !status.equals("ALL")) {
                try {
                    statusEnum = TicketStatus.valueOf(status);
                } catch (IllegalArgumentException e) {
                }
            }

            if (statusEnum != null) {
                spec = spec.and(TicketSpecs.hasStatus(statusEnum));
            }

            if (priority != null && !priority.equals("ALL")) {
                spec = spec.and(TicketSpecs.hasPriority(priority));
            }

            if (assigned != null && !assigned.equals("ALL")) {
                if (assigned.equals("Me")) {
                    spec = spec.and(TicketSpecs.isAssignedTo(currentUser));
                } else if (assigned.equals("Unassigned")) {
                    spec = spec.and(TicketSpecs.isUnassigned());
                }
            }

            return ticketRepository.findAll(spec);
        }
    }

    // Metodă pentru filtrare cu paginare (pentru listare)
    private Page<Ticket> searchTicketsWithFilters(
            String q,
            TicketStatus status,
            String priority,
            String assigned,
            User currentUser,
            Pageable pageable
    ) {
        if (q != null && !q.isBlank()) {
            List<Ticket> tickets = ticketRepository.searchByTitleOrComment(q);
            if (currentUser.getRole() == com.example.ticketmanager.user.Role.END_USER) {
                tickets = tickets.stream()
                    .filter(t -> t.getCreatedBy().getId().equals(currentUser.getId()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            if (status != null) {
                tickets = tickets.stream()
                    .filter(t -> t.getStatus() == status)
                    .collect(java.util.stream.Collectors.toList());
            }
            
            if (priority != null && !priority.equals("ALL")) {
                tickets = tickets.stream()
                    .filter(t -> priority.equals(t.getPriority()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            if (assigned != null && !assigned.equals("ALL")) {
                if (assigned.equals("Me")) {
                    tickets = tickets.stream()
                        .filter(t -> currentUser.equals(t.getAssignedTo()))
                        .collect(java.util.stream.Collectors.toList());
                } else if (assigned.equals("Unassigned")) {
                    tickets = tickets.stream()
                        .filter(t -> t.getAssignedTo() == null)
                        .collect(java.util.stream.Collectors.toList());
                }
            }
            
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), tickets.size());
            return new org.springframework.data.domain.PageImpl<>(
                tickets.subList(start, end), 
                pageable, 
                tickets.size()
            );
        } else {
            Specification<Ticket> spec = (root, query, cb) -> null;
            if (currentUser.getRole() == com.example.ticketmanager.user.Role.END_USER) {
                spec = spec.and(TicketSpecs.isCreatedBy(currentUser));
            }

            if (status != null) {
                spec = spec.and(TicketSpecs.hasStatus(status));
            }

            if (priority != null && !priority.equals("ALL")) {
                spec = spec.and(TicketSpecs.hasPriority(priority));
            }

            if (assigned != null && !assigned.equals("ALL")) {
                if (assigned.equals("Me")) {
                    spec = spec.and(TicketSpecs.isAssignedTo(currentUser));
                } else if (assigned.equals("Unassigned")) {
                    spec = spec.and(TicketSpecs.isUnassigned());
                }
            }

            return ticketRepository.findAll(spec, pageable);
        }
    }
}
