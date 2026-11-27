package com.stockmanager.repository;

import com.stockmanager.entity.InventoryStock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryStockRepository extends JpaRepository<InventoryStock, Long> {
}
