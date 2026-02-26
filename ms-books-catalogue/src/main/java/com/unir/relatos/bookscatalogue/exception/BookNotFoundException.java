package com.unir.relatos.bookscatalogue.exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String isbn) {
        super("Book not found for ISBN: " + isbn);
    }
}
