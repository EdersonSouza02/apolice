package com.itau.exception;

import com.itau.domain.enums.RequestStatus;

import java.util.UUID;

public class PolicyCancelNotAllowedException extends RuntimeException {
    public PolicyCancelNotAllowedException(UUID id, RequestStatus status) {
        super("Não é permitido cancelar Apólice com id: " + id + " com status " + status);
    }
}
