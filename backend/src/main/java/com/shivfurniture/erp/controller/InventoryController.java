package com.shivfurniture.erp.controller;

import com.shivfurniture.erp.model.InventoryLedger;
import com.shivfurniture.erp.repository.InventoryLedgerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryLedgerRepository ledgerRepository;

    @GetMapping
    public List<InventoryLedger> getAll() {
        return ledgerRepository.findAll();
    }
}
