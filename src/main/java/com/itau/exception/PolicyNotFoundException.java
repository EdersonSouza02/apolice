package com.itau.exception;

import java.util.UUID;


public class PolicyNotFoundException extends RuntimeException {
    public PolicyNotFoundException(UUID id) {
        super("Apólice não encontrada com id: " + id);
    }
}
