package com.example.ticketmanager.ticket;

import com.example.ticketmanager.user.User;
import org.springframework.data.jpa.domain.Specification;

public class TicketSpecs {

    public static Specification<Ticket> titleContains(String q) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("title")), "%" + q.toLowerCase() + "%");
    }

    public static Specification<Ticket> hasStatus(TicketStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Ticket> hasPriority(String priority) {
        return (root, query, cb) -> cb.equal(root.get("priority"), priority);
    }

    public static Specification<Ticket> isAssignedTo(User user) {
        return (root, query, cb) -> cb.equal(root.get("assignedTo"), user);
    }

    public static Specification<Ticket> isUnassigned() {
        return (root, query, cb) -> cb.isNull(root.get("assignedTo"));
    }

    public static Specification<Ticket> isCreatedBy(User user) {
        return (root, query, cb) -> cb.equal(root.get("createdBy"), user);
    }

}
