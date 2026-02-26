package com.unir.relatos.bookspayments.service;

import com.unir.relatos.bookspayments.client.CatalogueClient;
import com.unir.relatos.bookspayments.client.CatalogueFallbackClient;
import com.unir.relatos.bookspayments.dto.CatalogueBookDto;
import com.unir.relatos.bookspayments.dto.PurchaseItemRequest;
import com.unir.relatos.bookspayments.dto.PurchaseItemResponse;
import com.unir.relatos.bookspayments.dto.PurchaseRequest;
import com.unir.relatos.bookspayments.dto.PurchaseResponse;
import com.unir.relatos.bookspayments.dto.StockDecreaseBatchRequest;
import com.unir.relatos.bookspayments.dto.StockDecreaseItemRequest;
import com.unir.relatos.bookspayments.exception.CatalogueConflictException;
import com.unir.relatos.bookspayments.exception.IsbnNotFoundException;
import com.unir.relatos.bookspayments.model.Purchase;
import com.unir.relatos.bookspayments.model.PurchaseItem;
import com.unir.relatos.bookspayments.model.PurchaseStatus;
import com.unir.relatos.bookspayments.repository.PurchaseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import feign.RetryableException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

@Service
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final CatalogueClient catalogueClient;
    private final CatalogueFallbackClient catalogueFallbackClient;
    private final ObjectMapper objectMapper;

    public PurchaseService(PurchaseRepository purchaseRepository, CatalogueClient catalogueClient, CatalogueFallbackClient catalogueFallbackClient, ObjectMapper objectMapper) {
        this.purchaseRepository = purchaseRepository;
        this.catalogueClient = catalogueClient;
        this.catalogueFallbackClient = catalogueFallbackClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PurchaseResponse createPurchase(PurchaseRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Items list cannot be empty");
        }

        List<PricedItem> pricedItems = request.items().stream()
                .map(this::priceItemOrThrow)
                .collect(Collectors.toList());
        decreaseStockBatchOrThrow(request.items());

        Purchase purchase = new Purchase();
        purchase.setStatus(PurchaseStatus.SUCCESS);
        BigDecimal total = pricedItems.stream()
                .map(PricedItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        purchase.setTotal(total);
        purchase.setMessage(null);

        for (PricedItem item : pricedItems) {
            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setIsbn(item.isbn());
            purchaseItem.setQuantity(item.quantity());
            purchaseItem.setUnitPrice(item.unitPrice());
            purchaseItem.setLineTotal(item.lineTotal());
            purchase.addItem(purchaseItem);
        }

        Purchase saved = purchaseRepository.save(purchase);
        return toResponse(saved);
    }

    private void decreaseStockBatchOrThrow(List<PurchaseItemRequest> items) {
        List<StockDecreaseItemRequest> batchItems = items.stream()
                .map(item -> new StockDecreaseItemRequest(item.isbn(), item.quantity()))
                .collect(Collectors.toList());
        try {
            catalogueClient.decreaseStockBatch(new StockDecreaseBatchRequest(batchItems));
        } catch (RetryableException ex) {
            decreaseStockBatchFallbackOrThrow(batchItems);
        } catch (FeignException.NotFound ex) {
            throw new IsbnNotFoundException("One or more ISBN not found");
        } catch (FeignException.Conflict ex) {
            String message = extractCatalogueMessage(ex);
            String conflictMessage = message == null || message.isBlank()
                    ? "Conflict when reserving stock"
                    : message;
            throw new CatalogueConflictException(conflictMessage);
        } catch (FeignException.BadRequest ex) {
            String message = extractCatalogueMessage(ex);
            String badRequestMessage = message == null || message.isBlank()
                    ? "Invalid stock request"
                    : message;
            throw new IllegalArgumentException(badRequestMessage);
        } catch (FeignException ex) {
            handleCatalogueError(ex, null);
        }
    }

    private void handleCatalogueError(FeignException ex, String isbn) {
        int status = ex.status();
        String message = extractCatalogueMessage(ex);
        if (status == 404) {
            if (isbn == null || isbn.isBlank()) {
                throw new IsbnNotFoundException("One or more ISBN not found");
            }
            throw new IsbnNotFoundException(isbn);
        }
        if (status == 409) {
            String conflictMessage = message == null || message.isBlank()
                    ? (isbn == null || isbn.isBlank()
                        ? "Conflict when reserving stock"
                        : "Conflict when reserving stock for ISBN: " + isbn)
                    : message;
            throw new CatalogueConflictException(conflictMessage);
        }
        if (status == 400) {
            String badRequestMessage = message == null || message.isBlank()
                    ? (isbn == null || isbn.isBlank()
                        ? "Invalid stock request"
                        : "Invalid stock request for ISBN: " + isbn)
                    : message;
            throw new IllegalArgumentException(badRequestMessage);
        }
        throw ex;
    }

    private String extractCatalogueMessage(FeignException ex) {
        return extractCatalogueMessage(ex.contentUTF8());
    }

    private String extractCatalogueMessage(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(content);
            JsonNode message = node.get("message");
            if (message != null && !message.asText().isBlank()) {
                return message.asText();
            }
        } catch (Exception ignored) {
            return content;
        }
        return content;
    }

    private PurchaseResponse toResponse(Purchase purchase) {
        List<PurchaseItemResponse> items = purchase.getItems().stream()
                .map(item -> new PurchaseItemResponse(item.getIsbn(), item.getQuantity(), item.getUnitPrice(), item.getLineTotal()))
                .collect(Collectors.toList());
        return new PurchaseResponse(
                purchase.getId(),
                purchase.getStatus().name(),
                purchase.getCreatedAt(),
                items,
                purchase.getTotal()
        );
    }

    private PricedItem priceItemOrThrow(PurchaseItemRequest item) {
        CatalogueBookDto book = fetchBookOrThrow(item.isbn());
        BigDecimal unitPrice = normalizeMoney(book.price());
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()))
                .setScale(2, RoundingMode.HALF_UP);
        return new PricedItem(item.isbn(), item.quantity(), unitPrice, lineTotal);
    }

    private CatalogueBookDto fetchBookOrThrow(String isbn) {
        List<CatalogueBookDto> results;
        try {
            results = catalogueClient.getByIsbn(isbn);
        } catch (RetryableException ex) {
            results = getByIsbnFallbackOrThrow(isbn);
        }
        if (results == null || results.isEmpty()) {
            throw new IsbnNotFoundException(isbn);
        }
        return results.get(0);
    }

    private List<CatalogueBookDto> getByIsbnFallbackOrThrow(String isbn) {
        try {
            return catalogueFallbackClient.getByIsbn(isbn);
        } catch (HttpStatusCodeException ex) {
            handleHttpError(ex, isbn);
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("Catalogue service unavailable", ex);
        }
        throw new IllegalStateException("Catalogue service unavailable");
    }

    private void decreaseStockBatchFallbackOrThrow(List<StockDecreaseItemRequest> items) {
        try {
            catalogueFallbackClient.decreaseStockBatch(new StockDecreaseBatchRequest(items));
        } catch (HttpStatusCodeException ex) {
            handleHttpError(ex, null);
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("Catalogue service unavailable", ex);
        }
    }

    private void handleHttpError(HttpStatusCodeException ex, String isbn) {
        int status = ex.getStatusCode().value();
        String message = extractCatalogueMessage(ex.getResponseBodyAsString());
        if (status == 404) {
            if (isbn == null || isbn.isBlank()) {
                throw new IsbnNotFoundException("One or more ISBN not found");
            }
            throw new IsbnNotFoundException(isbn);
        }
        if (status == 409) {
            String conflictMessage = message == null || message.isBlank()
                    ? (isbn == null || isbn.isBlank()
                    ? "Conflict when reserving stock"
                    : "Conflict when reserving stock for ISBN: " + isbn)
                    : message;
            throw new CatalogueConflictException(conflictMessage);
        }
        if (status == 400) {
            String badRequestMessage = message == null || message.isBlank()
                    ? (isbn == null || isbn.isBlank()
                    ? "Invalid stock request"
                    : "Invalid stock request for ISBN: " + isbn)
                    : message;
            throw new IllegalArgumentException(badRequestMessage);
        }
        throw new IllegalStateException(message == null ? "Upstream catalogue error" : message);
    }

    private BigDecimal normalizeMoney(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("Book price is missing");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private record PricedItem(String isbn, Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }
}
