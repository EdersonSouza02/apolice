package com.itau.domain.enums;



public enum RequestStatus {
    RECEIVED,
    VALIDATED,
    PENDING,
    REJECT,
    APPROVED,
    CANCELED;

    public boolean canTransitionTo(RequestStatus next) {
        switch (this) {
            case RECEIVED:
                return next == VALIDATED || next == CANCELED || next == REJECT;
            case VALIDATED:
                return next == PENDING || next == REJECT || next == CANCELED;
            case PENDING:
                return next == APPROVED || next == REJECT || next == CANCELED || next == PENDING;
            case REJECT:
                return false;
            case APPROVED:
                return false;
            case CANCELED:
                return false;
            default:
                return false;
        }
    }
}
