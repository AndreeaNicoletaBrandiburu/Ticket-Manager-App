package com.example.ticketmanager.ticket;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {
    Page<Ticket> findByTitleContainingIgnoreCase(String q, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status IN :statuses")
    long countByStatusIn(@Param("statuses") List<TicketStatus> statuses);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.priority = :priority")
    long countByPriority(@Param("priority") String priority);
    
    @Query("SELECT DISTINCT t FROM Ticket t " +
           "LEFT JOIN Comment c ON c.ticket = t " +
           "LEFT JOIN TicketComment tc ON tc.ticket = t " +
           "WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(c.body) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(tc.content) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Ticket> searchByTitleOrComment(@Param("q") String q);
}
