package com.shivfurniture.erp.controller;

import com.shivfurniture.erp.model.PurchaseOrder;
import com.shivfurniture.erp.model.PurchaseOrderLine;
import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.repository.ProductRepository;
import com.shivfurniture.erp.repository.PurchaseOrderRepository;
import com.shivfurniture.erp.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderRepository poRepository;

    @Autowired
    private PurchaseOrderService poService;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public Page<PurchaseOrder> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return poRepository.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrder> getById(@PathVariable Long id) {
        return poRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public PurchaseOrder create(@RequestBody PurchaseOrder po) {
        po.setOrderNumber("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        po.setStatus(PurchaseOrder.PurchaseStatus.DRAFT);

        if (po.getLines() != null) {
            for (PurchaseOrderLine line : po.getLines()) {
                line.setPurchaseOrder(po);
                if (line.getProduct() != null && line.getProduct().getId() != null) {
                    Product p = productRepository.findById(line.getProduct().getId())
                            .orElseThrow(() -> new RuntimeException("Product not found"));
                    line.setProduct(p);
                }
            }
        }
        return poRepository.save(po);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<PurchaseOrder> confirm(@PathVariable Long id) {
        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PO not found"));
        po.setStatus(PurchaseOrder.PurchaseStatus.CONFIRMED);
        return ResponseEntity.ok(poRepository.save(po));
    }

    @PostMapping("/{id}/receive")
    public ResponseEntity<PurchaseOrder> receive(@PathVariable Long id) {
        return ResponseEntity.ok(poService.receiveOrder(id));
    }
}
