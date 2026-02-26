package com.unir.relatos.bookspayments.repository;

import com.unir.relatos.bookspayments.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
}
