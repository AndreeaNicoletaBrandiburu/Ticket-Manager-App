package com.example.ticketmanager.ticket;

import com.example.ticketmanager.user.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketCommentService {

    private final TicketCommentRepository repo;

    public TicketCommentService(TicketCommentRepository repo) {
        this.repo = repo;
    }

    public void addComment(Ticket ticket, User user, String message) {
        TicketComment comment = new TicketComment();
        comment.setContent(message);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setTicket(ticket);
        comment.setUser(user);
        repo.save(comment);
    }

    public List<TicketComment> getCommentsForTicket(Long ticketId) {
        return repo.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }
}
