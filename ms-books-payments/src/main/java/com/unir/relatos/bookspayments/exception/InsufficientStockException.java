package com.unir.relatos.bookspayments.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String isbn, Integer requested, Integer available) {
        super("Insufficient stock for " + isbn + ". Requested: " + requested + ", available: " + available);
    }
}
