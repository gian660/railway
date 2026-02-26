package com.unir.relatos.bookscatalogue.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String isbn, int requested, int available) {
        super("Insufficient stock for ISBN: " + isbn + ". Requested: " + requested + ", available: " + available);
    }
}
