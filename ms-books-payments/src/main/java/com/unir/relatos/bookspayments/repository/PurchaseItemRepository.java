package com.unir.relatos.bookspayments.repository;

import com.unir.relatos.bookspayments.model.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Long> {
}
