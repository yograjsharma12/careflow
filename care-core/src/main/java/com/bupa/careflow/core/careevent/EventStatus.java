package com.bupa.careflow.core.careevent;

/** Where an event stands now. */
public enum EventStatus {
    NOT_BOOKED,
    BOOKED,
    COMPLETED,
    MISSED,
    RESULT_AVAILABLE;

    public boolean canChangeTo(EventStatus next) {
        return switch (this) {
            case NOT_BOOKED -> next == BOOKED;
            case BOOKED -> next == COMPLETED || next == MISSED || next == RESULT_AVAILABLE;
            case COMPLETED, MISSED, RESULT_AVAILABLE -> false;
        };
    }
}
