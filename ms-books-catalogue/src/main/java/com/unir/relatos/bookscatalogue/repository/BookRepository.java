package com.unir.relatos.bookscatalogue.repository;

import com.unir.relatos.bookscatalogue.model.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    Optional<Book> findByIsbn(String isbn);

    @Query(value = "select distinct category from books where category is not null order by category", nativeQuery = true)
    List<String> findDistinctCategories();
}
