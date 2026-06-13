package com.shivfurniture.erp.repository;

import com.shivfurniture.erp.model.BoM;
import com.shivfurniture.erp.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BoMRepository extends JpaRepository<BoM, Long> {
    Optional<BoM> findByProduct(Product product);
}
