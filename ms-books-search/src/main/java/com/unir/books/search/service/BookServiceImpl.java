package com.unir.books.search.service;

import com.unir.books.search.controller.model.BooksQueryResponse;
import com.unir.books.search.data.BookRepository;
import com.unir.books.search.data.DataAccessRepository;
import com.unir.books.search.data.model.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final DataAccessRepository dataAccessRepository;
    private final BookRepository bookRepository;

    @Override
    public BooksQueryResponse getBooks(String title, String author, String category, Boolean aggregate) {
        return dataAccessRepository.findBooks(title, author, category, aggregate);
    }

    @Override
    public List<String> suggestBooks(String query) {
        return dataAccessRepository.suggestBooks(query);
    }

    @Override
    public Book getBook(String productId) {
        return dataAccessRepository.findById(productId).orElse(null);
    }

    @Override
    public Book indexBook(Book book) {
        return bookRepository.save(book);
    }

    @Override
    public Iterable<Book> indexBooks(List<Book> books) {
        return bookRepository.saveAll(books);
    }
}
