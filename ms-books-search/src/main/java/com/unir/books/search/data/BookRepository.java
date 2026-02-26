package com.unir.books.search.data;

import com.unir.books.search.data.model.Book;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends ElasticsearchRepository<Book, String> {

    List<Book> findByTitle(String title);

    List<Book> findByAuthor(String author);

    Optional<Book> findById(String id);

    List<Book> findByPublicationDate(LocalDate date);

    List<Book> findByAuthorAndPublicationDate(String author, LocalDate date);

    List<Book> findByTitleAndAuthor(String title, String author);

    List<Book> findByPublicationDateBetween(LocalDate start, LocalDate end);

    List<Book> findByPrice(BigDecimal price);

    List<Book> findByRating(Integer rating);

    List<Book> findByTitleContaining(String title);

    List<Book> findByAuthorContaining(String author);

    List<Book> findByCategory(String category);

    List<Book> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    List<Book> findByRatingBetween(Integer minRating, Integer maxRating);

    // Standard methods overrides for List return type
    Book save(Book book);

    void delete(Book book);

    List<Book> findAll();

    String id(String id);
}
