package com.shivfurniture.erp.controller;

import com.shivfurniture.erp.model.BoM;
import com.shivfurniture.erp.model.BoMItem;
import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.repository.BoMRepository;
import com.shivfurniture.erp.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/boms")
public class BoMController {

    @Autowired
    private BoMRepository bomRepository;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public List<BoM> getAll() {
        return bomRepository.findAll();
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<BoM> getByProduct(@PathVariable Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return bomRepository.findByProduct(product)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public BoM create(@RequestBody BoM bom) {
        if (bom.getProduct() != null && bom.getProduct().getId() != null) {
            Product p = productRepository.findById(bom.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            bom.setProduct(p);
        }

        if (bom.getItems() != null) {
            for (BoMItem item : bom.getItems()) {
                item.setBom(bom);
                if (item.getComponent() != null && item.getComponent().getId() != null) {
                    Product comp = productRepository.findById(item.getComponent().getId())
                            .orElseThrow(() -> new RuntimeException("Component not found"));
                    item.setComponent(comp);
                }
            }
        } else {
            bom.setItems(new ArrayList<>());
        }

        return bomRepository.save(bom);
    }
}
