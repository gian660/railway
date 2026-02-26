package com.unir.relatos.bookscatalogue.repository;

import com.unir.relatos.bookscatalogue.model.Book;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class BookSpecifications {
    private BookSpecifications() {
    }

    public static Specification<Book> titleContains(String title) {
        return (root, query, cb) -> {
            if (title == null) {
                return null;
            }
            if (title.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }

    public static Specification<Book> authorContains(String author) {
        return (root, query, cb) -> {
            if (author == null) {
                return null;
            }
            if (author.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("author")), "%" + author.toLowerCase() + "%");
        };
    }

    public static Specification<Book> categoryContains(String category) {
        return (root, query, cb) -> {
            if (category == null) {
                return null;
            }
            if (category.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("category")), "%" + category.toLowerCase() + "%");
        };
    }

    public static Specification<Book> isbnEquals(String isbn) {
        return (root, query, cb) -> {
            if (isbn == null) {
                return null;
            }
            if (isbn.isBlank()) {
                return null;
            }
            return cb.equal(root.get("isbn"), isbn);
        };
    }

    public static Specification<Book> visibleEquals(Boolean visible) {
        return (root, query, cb) -> {
            if (visible == null) {
                return null;
            }
            return cb.equal(root.get("visible"), visible);
        };
    }

    public static Specification<Book> publicationDateFrom(LocalDate from) {
        return (root, query, cb) -> {
            if (from == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.get("publicationDate"), from);
        };
    }

    public static Specification<Book> publicationDateTo(LocalDate to) {
        return (root, query, cb) -> {
            if (to == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("publicationDate"), to);
        };
    }

    public static Specification<Book> ratingBetween(Integer minRating, Integer maxRating) {
        return (root, query, cb) -> {
            if (minRating == null) {
                if (maxRating == null) {
                    return null;
                }
                return cb.lessThanOrEqualTo(root.get("rating"), maxRating);
            }
            if (maxRating == null) {
                return cb.greaterThanOrEqualTo(root.get("rating"), minRating);
            }
            return cb.between(root.get("rating"), minRating, maxRating);
        };
    }

    public static Specification<Book> publicationDateEquals(LocalDate date) {
        return (root, query, cb) -> {
            if (date == null) {
                return null;
            }
            return cb.equal(root.get("publicationDate"), date);
        };
    }

    public static Specification<Book> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, cb) -> {
            if (minPrice == null) {
                if (maxPrice == null) {
                    return null;
                }
                return cb.lessThanOrEqualTo(root.get("price"), maxPrice);
            }
            if (maxPrice == null) {
                return cb.greaterThanOrEqualTo(root.get("price"), minPrice);
            }
            return cb.between(root.get("price"), minPrice, maxPrice);
        };
    }

    public static Specification<Book> stockBetween(Integer minStock, Integer maxStock) {
        return (root, query, cb) -> {
            if (minStock == null) {
                if (maxStock == null) {
                    return null;
                }
                return cb.lessThanOrEqualTo(root.get("stock"), maxStock);
            }
            if (maxStock == null) {
                return cb.greaterThanOrEqualTo(root.get("stock"), minStock);
            }
            return cb.between(root.get("stock"), minStock, maxStock);
        };
    }

    public static Specification<Book> descriptionContains(String description) {
        return (root, query, cb) -> {
            if (description == null) {
                return null;
            }
            if (description.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%");
        };
    }

    public static Specification<Book> imgUrlContains(String imgUrl) {
        return (root, query, cb) -> {
            if (imgUrl == null) {
                return null;
            }
            if (imgUrl.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("imgUrl")), "%" + imgUrl.toLowerCase() + "%");
        };
    }
}
