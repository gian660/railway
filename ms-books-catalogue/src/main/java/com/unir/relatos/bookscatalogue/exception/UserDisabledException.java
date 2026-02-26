package com.unir.relatos.bookscatalogue.exception;

public class UserDisabledException extends RuntimeException {
    public UserDisabledException(String email) {
        super("User is disabled: " + email);
    }
}
