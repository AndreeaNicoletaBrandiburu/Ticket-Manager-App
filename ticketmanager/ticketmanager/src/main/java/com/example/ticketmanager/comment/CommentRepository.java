package com.example.ticketmanager.comment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    @Query("SELECT c FROM Comment c WHERE c.ticket.id = :ticketId ORDER BY c.createdAt DESC")
    List<Comment> findByTicketIdOrderByCreatedAtDesc(@Param("ticketId") Long ticketId);
}
