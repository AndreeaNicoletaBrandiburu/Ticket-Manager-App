package com.example.ticketmanager.ticket;

import java.util.Set;

public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;


    public Set<TicketAction> allowedActions() {
        return switch (this) {
            case OPEN         -> Set.of(TicketAction.START);
            case IN_PROGRESS  -> Set.of(TicketAction.RESOLVE);
            case RESOLVED     -> Set.of(TicketAction.CLOSE, TicketAction.REOPEN);
            case CLOSED       -> Set.of(TicketAction.REOPEN);
        };
    }


    public TicketStatus next(TicketAction action) {
        return switch (this) {
            case OPEN -> switch (action) {
                case START -> IN_PROGRESS;
                default -> throw new IllegalStateException("Action not allowed from OPEN: " + action);
            };
            case IN_PROGRESS -> switch (action) {
                case RESOLVE -> RESOLVED;
                default -> throw new IllegalStateException("Action not allowed from IN_PROGRESS: " + action);
            };
            case RESOLVED -> switch (action) {
                case CLOSE -> CLOSED;
                case REOPEN -> IN_PROGRESS;
                default -> throw new IllegalStateException("Action not allowed from RESOLVED: " + action);
            };
            case CLOSED -> switch (action) {
                case REOPEN -> IN_PROGRESS;
                default -> throw new IllegalStateException("Action not allowed from CLOSED: " + action);
            };
        };
    }

    public boolean allows(TicketAction action) {
        return allowedActions().contains(action);
    }
}
