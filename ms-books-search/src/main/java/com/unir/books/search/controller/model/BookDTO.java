package com.unir.books.search.controller.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {
    private Long id;
    private String title;
    private String author;
    private String category;
    private String description;
    private BigDecimal price;
    private LocalDate publicationDate;
    private Integer rating;
    private Integer stock;
    private Boolean visible;
    private String isbn;
    private String imgUrl;
}
