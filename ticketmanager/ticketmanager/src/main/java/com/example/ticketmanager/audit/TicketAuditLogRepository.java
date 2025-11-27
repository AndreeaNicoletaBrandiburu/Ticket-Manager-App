package com.example.ticketmanager.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketAuditLogRepository extends JpaRepository<TicketAuditLog, Long> {
    List<TicketAuditLog> findByTicketIdOrderByPerformedAtDesc(Long ticketId);
}
