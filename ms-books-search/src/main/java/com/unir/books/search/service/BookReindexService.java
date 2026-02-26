package com.unir.books.search.service;

import com.unir.books.search.controller.model.BookDTO;
import com.unir.books.search.data.BookRepository;
import com.unir.books.search.data.model.Book;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookReindexService {

    @Value("${catalogue.base-url:http://api-gateway:8762/ms-books-catalogue}")
    private String catalogueBaseUrl;

    private final BookRepository bookRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public int reindexBooksFromCatalogue() {
        String catalogueUrl = catalogueBaseUrl + "/books";

        List<BookDTO> catalogueBooks = fetchBooksFromCatalogue(catalogueUrl);

        // Step 1: clear current index content.
        bookRepository.deleteAll();

        // Step 2: map catalogue DTOs to search documents and bulk index them.
        List<Book> documents = catalogueBooks.stream()
                .map(this::toSearchBook)
                .toList();

        if (documents.isEmpty()) {
            return 0;
        }

        List<Book> savedDocs = new ArrayList<>();
        bookRepository.saveAll(documents).forEach(savedDocs::add);
        return savedDocs.size();
    }

    private List<BookDTO> fetchBooksFromCatalogue(String catalogueUrl) {
        try {
            ResponseEntity<List<BookDTO>> response = restTemplate.exchange(
                    catalogueUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {
                    });

            List<BookDTO> body = response.getBody();
            return CollectionUtils.isEmpty(body) ? List.of() : body;
        } catch (RestClientException ex) {
            log.error("Failed to fetch books from catalogue URL: {}", catalogueUrl, ex);
            throw new IllegalStateException("Catalogue service call failed", ex);
        }
    }

    private Book toSearchBook(BookDTO dto) {
        return Book.builder()
                // Elasticsearch _id stays as String.
                .id(dto.getId() != null ? String.valueOf(dto.getId()) : null)
                // Business identifier from catalogue.
                .idBook(dto.getId())
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .category(dto.getCategory())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .publicationDate(dto.getPublicationDate())
                .rating(dto.getRating())
                .isbn(dto.getIsbn())
                .build();
    }
}
