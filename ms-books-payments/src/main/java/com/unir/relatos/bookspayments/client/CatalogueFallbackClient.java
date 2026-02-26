package com.unir.relatos.bookspayments.client;

import com.unir.relatos.bookspayments.dto.CatalogueBookDto;
import com.unir.relatos.bookspayments.dto.StockDecreaseBatchRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class CatalogueFallbackClient {
    private final RestTemplate restTemplate;
    private final String primaryUrl;
    private final String fallbackUrl;

    public CatalogueFallbackClient(
            RestTemplate restTemplate,
            @Value("${CATALOGUE_URL:http://api-gateway:8762/ms-books-catalogue}") String primaryUrl,
            @Value("${CATALOGUE_URL_FALLBACK:http://ms-books-catalogue:8082}") String fallbackUrl
    ) {
        this.restTemplate = restTemplate;
        this.primaryUrl = trimTrailingSlash(primaryUrl);
        this.fallbackUrl = trimTrailingSlash(fallbackUrl);
    }

    public List<CatalogueBookDto> getByIsbn(String isbn) {
        String path = "/books";
        String query = UriComponentsBuilder.fromPath(path)
                .queryParam("isbn", isbn)
                .build()
                .toUriString();
        return getWithFallback(query, new ParameterizedTypeReference<>() {});
    }

    public void decreaseStockBatch(StockDecreaseBatchRequest request) {
        String path = "/books/stock";
        patchWithFallback(path, request);
    }

    private List<CatalogueBookDto> getWithFallback(String pathWithQuery, ParameterizedTypeReference<List<CatalogueBookDto>> type) {
        ResponseEntity<List<CatalogueBookDto>> response = restTemplate.exchange(
                primaryUrl + pathWithQuery,
                HttpMethod.GET,
                null,
                type
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            response = restTemplate.exchange(
                    fallbackUrl + pathWithQuery,
                    HttpMethod.GET,
                    null,
                    type
            );
        }
        return response.getBody();
    }

    private void patchWithFallback(String path, Object body) {
        HttpEntity<Object> entity = new HttpEntity<>(body);
        ResponseEntity<Void> response = restTemplate.exchange(
                primaryUrl + path,
                HttpMethod.PATCH,
                entity,
                Void.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            restTemplate.exchange(
                    fallbackUrl + path,
                    HttpMethod.PATCH,
                    entity,
                    Void.class
            );
        }
    }

    private String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
