package com.shivfurniture.erp.repository;

import com.shivfurniture.erp.model.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
}
