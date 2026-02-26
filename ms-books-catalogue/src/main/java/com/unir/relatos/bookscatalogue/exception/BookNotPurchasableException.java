package com.unir.relatos.bookscatalogue.exception;

public class BookNotPurchasableException extends RuntimeException {
    public BookNotPurchasableException(String isbn) {
        super("Book not purchasable (not visible) for ISBN: " + isbn);
    }
}
