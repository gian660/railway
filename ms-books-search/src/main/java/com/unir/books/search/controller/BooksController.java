package com.unir.books.search.controller;

import com.unir.books.search.data.model.Book;
import com.unir.books.search.service.BookReindexService;
import com.unir.books.search.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
public class BooksController {
    private final BookService bookService;
    private final BookReindexService bookReindexService;

    @GetMapping("/books")
    public com.unir.books.search.controller.model.BooksQueryResponse getBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "false") Boolean aggregate) {

        return bookService.getBooks(title, author, category, aggregate);
    }

    @GetMapping("/books/suggest")
    public List<String> suggestBooks(@RequestParam String q) {
        return bookService.suggestBooks(q);
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<Book> getBook(
            @PathVariable String bookId) {
        Book book = bookService.getBook(bookId);
        if (book != null) {
            return ResponseEntity.ok(book);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    @PostMapping("/books")
    public ResponseEntity<Book> indexBook(@RequestBody Book book) {
        return ResponseEntity.ok(bookService.indexBook(book));
    }


    @PostMapping("/books/bulk")
    public ResponseEntity<Iterable<Book>> indexBooks(@RequestBody List<Book> books) {
        return ResponseEntity.ok(bookService.indexBooks(books));
    }

    @PostMapping("/books/reindex")
    public ResponseEntity<Map<String, Object>> reindex() {
        try {
            int indexedCount = bookReindexService.reindexBooksFromCatalogue();
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("indexed", indexedCount);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error reindexing books from catalogue", ex);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", ex.getMessage() != null ? ex.getMessage() : "Failed to reindex books");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
