package com.unir.books.search.service;

import com.unir.books.search.controller.model.BooksQueryResponse;
import com.unir.books.search.data.model.Book;

import java.util.List;

public interface BookService {
    BooksQueryResponse getBooks(String title, String author, String category, Boolean aggregate);
    List<String> suggestBooks(String query);

    Book getBook(String productId);

    Book indexBook(Book book);

    Iterable<Book> indexBooks(List<Book> books);
}
