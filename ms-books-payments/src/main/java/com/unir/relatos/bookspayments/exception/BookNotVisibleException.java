package com.unir.relatos.bookspayments.exception;

public class BookNotVisibleException extends RuntimeException {
    public BookNotVisibleException(String isbn) {
        super("Book is not visible: " + isbn);
    }
}
