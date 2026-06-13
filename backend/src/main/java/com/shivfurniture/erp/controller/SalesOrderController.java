package com.shivfurniture.erp.controller;

import com.shivfurniture.erp.model.SalesOrder;
import com.shivfurniture.erp.model.SalesOrderLine;
import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.repository.ProductRepository;
import com.shivfurniture.erp.repository.SalesOrderRepository;
import com.shivfurniture.erp.service.SalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {

    @Autowired
    private SalesOrderRepository salesOrderRepository;

    @Autowired
    private SalesOrderService salesOrderService;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public Page<SalesOrder> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return salesOrderRepository.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesOrder> getById(@PathVariable Long id) {
        return salesOrderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public SalesOrder create(@RequestBody SalesOrder order) {
        order.setOrderNumber("SO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setStatus(SalesOrder.OrderStatus.DRAFT);

        if (order.getLines() != null) {
            for (SalesOrderLine line : order.getLines()) {
                line.setSalesOrder(order);
                if (line.getProduct() != null && line.getProduct().getId() != null) {
                    Product p = productRepository.findById(line.getProduct().getId())
                            .orElseThrow(() -> new RuntimeException("Product not found"));
                    line.setProduct(p);
                }
            }
        }

        return salesOrderRepository.save(order);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<SalesOrder> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(salesOrderService.confirmOrder(id));
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<SalesOrder> deliver(@PathVariable Long id) {
        return ResponseEntity.ok(salesOrderService.deliverOrder(id));
    }
}
