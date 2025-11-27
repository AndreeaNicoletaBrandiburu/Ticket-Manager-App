package com.example.ticketmanager.ticket;

import com.example.ticketmanager.user.Role;

public record TicketUiActions(boolean canStart, boolean canResolve, boolean canClose, boolean canReopen) {
    public static TicketUiActions fromStatus(TicketStatus s) {
        return new TicketUiActions(
            s.allows(TicketAction.START),
            s.allows(TicketAction.RESOLVE),
            s.allows(TicketAction.CLOSE),
            s.allows(TicketAction.REOPEN)
        );
    }
    
    public static TicketUiActions from(TicketStatus status, Role role) {
        return switch (status) {
            case OPEN -> new TicketUiActions(true, false, false, false);
            case IN_PROGRESS -> new TicketUiActions(false, true, true, false); // oricine poate închide
            case RESOLVED -> new TicketUiActions(false, false, true, false);
            case CLOSED -> new TicketUiActions(false, false, false, true);
        };
    }
}
