package com.unir.relatos.bookscatalogue.service;

import com.unir.relatos.bookscatalogue.exception.BookNotFoundException;
import com.unir.relatos.bookscatalogue.exception.BookNotPurchasableException;
import com.unir.relatos.bookscatalogue.exception.InsufficientStockException;
import com.unir.relatos.bookscatalogue.model.Book;
import com.unir.relatos.bookscatalogue.repository.BookRepository;
import com.unir.relatos.bookscatalogue.repository.BookSpecifications;
import com.unir.relatos.bookscatalogue.dto.StockDecreaseItemRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Book getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    public Book create(Book book) {
        return repository.save(book);
    }

    public Book update(Long id, Book updated) {
        Book existing = getById(id);
        updated.setId(existing.getId());
        return repository.save(updated);
    }

    public Book patch(Long id, Book partial) {
        Book existing = getById(id);
        if (partial.getTitle() != null) {
            existing.setTitle(partial.getTitle());
        }
        if (partial.getAuthor() != null) {
            existing.setAuthor(partial.getAuthor());
        }
        if (partial.getPublicationDate() != null) {
            existing.setPublicationDate(partial.getPublicationDate());
        }
        if (partial.getCategory() != null) {
            existing.setCategory(partial.getCategory());
        }
        if (partial.getIsbn() != null) {
            existing.setIsbn(partial.getIsbn());
        }
        if (partial.getRating() != null) {
            existing.setRating(partial.getRating());
        }
        if (partial.getVisible() != null) {
            existing.setVisible(partial.getVisible());
        }
        if (partial.getStock() != null) {
            existing.setStock(partial.getStock());
        }
        return repository.save(existing);
    }

    public void delete(Long id) {
        Book existing = getById(id);
        repository.delete(existing);
    }

    public List<Book> search(
        String title,
        String author,
        String category,
        String isbn,
        Integer minRating,
        Integer maxRating,
        Boolean visible,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer minStock,
        Integer maxStock,
        String description,
        String imgUrl,
        LocalDate publicationDate,
        LocalDate publishedFrom,
        LocalDate publishedTo
    ) {
        Specification<Book> spec = Specification.where(BookSpecifications.titleContains(title))
            .and(BookSpecifications.authorContains(author))
            .and(BookSpecifications.categoryContains(category))
            .and(BookSpecifications.isbnEquals(isbn))
            .and(BookSpecifications.visibleEquals(visible))
            .and(BookSpecifications.priceBetween(minPrice, maxPrice))
            .and(BookSpecifications.stockBetween(minStock, maxStock))
            .and(BookSpecifications.descriptionContains(description))
            .and(BookSpecifications.imgUrlContains(imgUrl))
            .and(BookSpecifications.publicationDateEquals(publicationDate))
            .and(BookSpecifications.publicationDateFrom(publishedFrom))
            .and(BookSpecifications.publicationDateTo(publishedTo))
            .and(BookSpecifications.ratingBetween(minRating, maxRating));
        return repository.findAll(spec);
    }

    public List<String> getCategories() {
        return repository.findDistinctCategories();
    }

    public void decreaseStock(String isbn, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        Book book = repository.findByIsbn(isbn).orElseThrow(() -> new BookNotFoundException(isbn));
        if (!Boolean.TRUE.equals(book.getVisible())) {
            throw new BookNotPurchasableException(isbn);
        }
        int available = book.getStock() == null ? 0 : book.getStock();
        if (available < quantity) {
            throw new InsufficientStockException(isbn, quantity, available);
        }
        book.setStock(available - quantity);
        repository.save(book);
    }

    public void decreaseStockBatch(List<StockDecreaseItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Items list cannot be empty");
        }
        for (StockDecreaseItemRequest item : items) {
            decreaseStock(item.isbn(), item.quantity());
        }
    }
}
