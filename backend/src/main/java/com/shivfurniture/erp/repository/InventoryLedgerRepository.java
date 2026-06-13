package com.shivfurniture.erp.repository;

import com.shivfurniture.erp.model.InventoryLedger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryLedgerRepository extends JpaRepository<InventoryLedger, Long> {
}
