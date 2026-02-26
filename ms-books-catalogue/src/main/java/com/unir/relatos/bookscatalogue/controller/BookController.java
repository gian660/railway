package com.unir.relatos.bookscatalogue.controller;

import com.unir.relatos.bookscatalogue.dto.StockDecreaseBatchRequest;
import com.unir.relatos.bookscatalogue.dto.StockDecreaseRequest;
import com.unir.relatos.bookscatalogue.model.Book;
import com.unir.relatos.bookscatalogue.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
@Validated
public class BookController {
    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Book> create(@Valid @RequestBody BookRequest request) {
        Book created = service.create(toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        Book updated = service.update(id, toEntity(request));
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Book> patch(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
        Book updated = service.patch(id, toPartial(request));
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{isbn}/stock")
    public ResponseEntity<Void> decreaseStock(@PathVariable String isbn, @Valid @RequestBody StockDecreaseRequest request) {
        service.decreaseStock(isbn, request.quantity());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/stock")
    public ResponseEntity<Void> decreaseStockBatch(@Valid @RequestBody StockDecreaseBatchRequest request) {
        service.decreaseStockBatch(request.items());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<Book>> search(
        @RequestParam(required = false) String title,
        @RequestParam(required = false) String author,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String isbn,
        @RequestParam(required = false) @Min(1) @Max(5) Integer minRating,
        @RequestParam(required = false) @Min(1) @Max(5) Integer maxRating,
        @RequestParam(required = false) Boolean visible,
        @RequestParam(required = false) @DecimalMin("0.00") BigDecimal minPrice,
        @RequestParam(required = false) @DecimalMin("0.00") BigDecimal maxPrice,
        @RequestParam(required = false) @Min(0) Integer minStock,
        @RequestParam(required = false) @Min(0) Integer maxStock,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) String imgUrl,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publicationDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedTo
    ) {
        List<Book> results = service.search(
            title,
            author,
            category,
            isbn,
            minRating,
            maxRating,
            visible,
            minPrice,
            maxPrice,
            minStock,
            maxStock,
            description,
            imgUrl,
            publicationDate,
            publishedFrom,
            publishedTo
        );
        return ResponseEntity.ok(results);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> categories() {
        return ResponseEntity.ok(service.getCategories());
    }

    private Book toEntity(BookRequest request) {
        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setPublicationDate(request.publicationDate());
        book.setCategory(request.category());
        book.setIsbn(request.isbn());
        book.setRating(request.rating());
        book.setPrice(request.price());
        book.setDescription(request.description());
        book.setImgUrl(request.imgUrl());
        book.setVisible(request.visible());
        book.setStock(request.stock());
        return book;
    }

    private Book toPartial(BookPatchRequest request) {
        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setPublicationDate(request.publicationDate());
        book.setCategory(request.category());
        book.setIsbn(request.isbn());
        book.setRating(request.rating());
        book.setPrice(request.price());
        book.setDescription(request.description());
        book.setImgUrl(request.imgUrl());
        book.setVisible(request.visible());
        book.setStock(request.stock());
        return book;
    }

    public record BookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotNull @PastOrPresent LocalDate publicationDate,
        @NotBlank String category,
        @NotBlank String isbn,
        @NotNull @Min(1) @Max(5) Integer rating,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        @Size(max = 2000) String description,
        String imgUrl,
        @NotNull Boolean visible,
        @Min(0) Integer stock
    ) {
    }

    public record BookPatchRequest(
        @Size(min = 1, max = 255) String title,
        @Size(min = 1, max = 255) String author,
        @PastOrPresent LocalDate publicationDate,
        @Size(min = 1, max = 255) String category,
        @Size(min = 1, max = 20) String isbn,
        @Min(1) @Max(5) Integer rating,
        @DecimalMin("0.00") BigDecimal price,
        @Size(max = 2000) String description,
        String imgUrl,
        Boolean visible,
        @Min(0) Integer stock
    ) {
    }
}
