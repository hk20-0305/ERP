package com.shivfurniture.erp.repository;

import com.shivfurniture.erp.model.ManufacturingOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManufacturingOrderRepository extends JpaRepository<ManufacturingOrder, Long> {
}
