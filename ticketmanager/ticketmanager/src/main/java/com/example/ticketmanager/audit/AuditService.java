package com.example.ticketmanager.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    
    private final TicketAuditLogRepository auditRepo;

    public AuditService(TicketAuditLogRepository auditRepo) {
        this.auditRepo = auditRepo;
    }

    @Transactional
    public void log(Long ticketId, String actionType, String user, String message) {
        TicketAuditLog log = new TicketAuditLog();
        log.setTicketId(ticketId);
        log.setActionType(actionType);
        log.setPerformedBy(user);
        log.setMessage(message);
        auditRepo.save(log);
    }

    // Metode helper pentru acțiuni comune
    public void logStatusChange(Long ticketId, String user, String oldStatus, String newStatus) {
        log(ticketId, "STATUS_CHANGE", user, 
            "Changed status from " + oldStatus + " to " + newStatus);
    }

    public void logAssignment(Long ticketId, String user, String assignedTo) {
        log(ticketId, "ASSIGNMENT", user, 
            "Assigned ticket to " + assignedTo);
    }

    public void logComment(Long ticketId, String user) {
        log(ticketId, "COMMENT", user, 
            "Added a comment");
    }

    public void logTicketCreation(Long ticketId, String user, String title) {
        log(ticketId, "CREATION", user, 
            "Created ticket: " + title);
    }

    public void logTicketDeletion(Long ticketId, String user, String title) {
        log(ticketId, "DELETION", user, 
            "Deleted ticket: " + title);
    }

    public void logPriorityChange(Long ticketId, String user, String oldPriority, String newPriority) {
        log(ticketId, "PRIORITY_CHANGE", user, 
            "Changed priority from " + oldPriority + " to " + newPriority);
    }
}
