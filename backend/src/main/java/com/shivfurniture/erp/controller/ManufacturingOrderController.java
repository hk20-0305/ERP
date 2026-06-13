package com.shivfurniture.erp.controller;

import com.shivfurniture.erp.model.ManufacturingOrder;
import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.repository.ManufacturingOrderRepository;
import com.shivfurniture.erp.repository.ProductRepository;
import com.shivfurniture.erp.service.ManufacturingOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/manufacturing-orders")
public class ManufacturingOrderController {

    @Autowired
    private ManufacturingOrderRepository moRepository;

    @Autowired
    private ManufacturingOrderService moService;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public Page<ManufacturingOrder> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return moRepository.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ManufacturingOrder> getById(@PathVariable Long id) {
        return moRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ManufacturingOrder create(@RequestBody ManufacturingOrder mo) {
        mo.setOrderNumber("MO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        mo.setStatus(ManufacturingOrder.ManufacturingStatus.DRAFT);

        if (mo.getProduct() != null && mo.getProduct().getId() != null) {
            Product p = productRepository.findById(mo.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            mo.setProduct(p);
        }
        return moRepository.save(mo);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ManufacturingOrder> confirm(@PathVariable Long id) {
        ManufacturingOrder mo = moRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MO not found"));
        mo.setStatus(ManufacturingOrder.ManufacturingStatus.CONFIRMED);
        return ResponseEntity.ok(moRepository.save(mo));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<ManufacturingOrder> start(@PathVariable Long id) {
        return ResponseEntity.ok(moService.startProduction(id));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ManufacturingOrder> complete(@PathVariable Long id) {
        return ResponseEntity.ok(moService.completeProduction(id));
    }
}
