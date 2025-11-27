package com.example.ticketmanager.ticket;

import com.example.ticketmanager.user.Role;
import com.example.ticketmanager.ticket.dto.TicketResp;

public class TicketUi {
    
    public static String statusBadge(String status) {
        if (status == null) return " badge-slate";
        return switch (status) {
            case "OPEN" -> " badge-cyan";
            case "IN_PROGRESS" -> " badge-primary";
            case "RESOLVED" -> " badge-amber";
            case "CLOSED" -> " badge-green";
            default -> " badge-slate";
        };
    }
    
    public static String priorityBadge(String priority) {
        if (priority == null) return " badge-slate";
        return switch (priority) {
            case "LOW" -> " badge-slate";
            case "MEDIUM" -> " badge-primary";
            case "HIGH" -> " badge-amber";
            case "URGENT" -> " badge-red";
            default -> " badge-slate";
        };
    }
    
    public static TicketUiActions getActionsForTicket(Ticket ticket, Role userRole) {
        return TicketUiActions.from(ticket.getStatus(), userRole);
    }
    
    public static TicketUiActions getActionsForTicketResp(TicketResp ticketResp, Role userRole) {
        return TicketUiActions.from(ticketResp.status(), userRole);
    }
}
