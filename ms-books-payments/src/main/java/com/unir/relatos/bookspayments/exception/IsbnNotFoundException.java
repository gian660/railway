package com.unir.relatos.bookspayments.exception;

public class IsbnNotFoundException extends RuntimeException {
    public IsbnNotFoundException(String isbn) {
        super("ISBN not found: " + isbn);
    }
}
