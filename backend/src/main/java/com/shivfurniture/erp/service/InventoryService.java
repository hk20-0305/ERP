package com.shivfurniture.erp.service;

import com.shivfurniture.erp.model.InventoryLedger;
import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.repository.InventoryLedgerRepository;
import com.shivfurniture.erp.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryLedgerRepository ledgerRepository;

    @Transactional
    public void addStock(Product product, Integer quantity, InventoryLedger.MovementType type, String reference) {
        product.setOnHandQuantity(product.getOnHandQuantity() + quantity);
        productRepository.save(product);

        InventoryLedger entry = new InventoryLedger();
        entry.setProduct(product);
        entry.setQuantityChange(quantity);
        entry.setType(type);
        entry.setReference(reference);
        ledgerRepository.save(entry);
    }

    @Transactional
    public void consumeStock(Product product, Integer quantity, InventoryLedger.MovementType type, String reference) {
        product.setOnHandQuantity(product.getOnHandQuantity() - quantity);
        productRepository.save(product);

        InventoryLedger entry = new InventoryLedger();
        entry.setProduct(product);
        entry.setQuantityChange(-quantity);
        entry.setType(type);
        entry.setReference(reference);
        ledgerRepository.save(entry);
    }

    @Transactional
    public void reserveStock(Product product, Integer quantity) {
        product.setReservedQuantity(product.getReservedQuantity() + quantity);
        productRepository.save(product);
    }

    @Transactional
    public void releaseReservation(Product product, Integer quantity) {
        product.setReservedQuantity(Math.max(0, product.getReservedQuantity() - quantity));
        productRepository.save(product);
    }
}
