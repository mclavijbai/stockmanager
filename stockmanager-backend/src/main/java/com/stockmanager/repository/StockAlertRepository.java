package com.stockmanager.repository;

import com.stockmanager.entity.StockAlert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
}
