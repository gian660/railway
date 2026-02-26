package com.unir.relatos.bookspayments.client;

import com.unir.relatos.bookspayments.dto.CatalogueBookDto;
import com.unir.relatos.bookspayments.dto.StockDecreaseBatchRequest;
import com.unir.relatos.bookspayments.dto.StockDecreaseRequest;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ms-books-catalogue")
public interface CatalogueClient {
    @GetMapping("/books")
    List<CatalogueBookDto> getByIsbn(@RequestParam("isbn") String isbn);

    @PatchMapping(value = "/books/{isbn}/stock", consumes = MediaType.APPLICATION_JSON_VALUE)
    void decreaseStock(@PathVariable("isbn") String isbn, @RequestBody StockDecreaseRequest request);

    @PatchMapping(value = "/books/stock", consumes = MediaType.APPLICATION_JSON_VALUE)
    void decreaseStockBatch(@RequestBody StockDecreaseBatchRequest request);
}
