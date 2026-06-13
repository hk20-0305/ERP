package com.shivfurniture.erp.service;

import com.shivfurniture.erp.model.*;
import com.shivfurniture.erp.repository.BoMRepository;
import com.shivfurniture.erp.repository.ManufacturingOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ManufacturingOrderService {

    @Autowired
    private ManufacturingOrderRepository moRepository;

    @Autowired
    private BoMRepository bomRepository;

    @Autowired
    private InventoryService inventoryService;

    @Transactional
    public ManufacturingOrder startProduction(Long moId) {
        ManufacturingOrder mo = moRepository.findById(moId)
                .orElseThrow(() -> new RuntimeException("MO not found"));

        BoM bom = bomRepository.findByProduct(mo.getProduct())
                .orElseThrow(() -> new RuntimeException("No BoM found for " + mo.getProduct().getName()));

        for (BoMItem item : bom.getItems()) {
            int needed = item.getQuantity() * mo.getQuantity();
            if (item.getComponent().getFreeToUseQuantity() < needed) {
                throw new RuntimeException("Not enough components: " + item.getComponent().getName());
            }
            inventoryService.reserveStock(item.getComponent(), needed);
        }

        mo.setStatus(ManufacturingOrder.ManufacturingStatus.IN_PROGRESS);
        return moRepository.save(mo);
    }

    @Transactional
    public ManufacturingOrder completeProduction(Long moId) {
        ManufacturingOrder mo = moRepository.findById(moId)
                .orElseThrow(() -> new RuntimeException("MO not found"));

        BoM bom = bomRepository.findByProduct(mo.getProduct())
                .orElseThrow(() -> new RuntimeException("No BoM found"));

        for (BoMItem item : bom.getItems()) {
            int needed = item.getQuantity() * mo.getQuantity();
            inventoryService.consumeStock(item.getComponent(), needed,
                    InventoryLedger.MovementType.MANUFACTURING_CONSUMPTION, mo.getOrderNumber());
            inventoryService.releaseReservation(item.getComponent(), needed);
        }

        inventoryService.addStock(mo.getProduct(), mo.getQuantity(),
                InventoryLedger.MovementType.MANUFACTURING_PRODUCTION, mo.getOrderNumber());

        mo.setStatus(ManufacturingOrder.ManufacturingStatus.COMPLETED);
        mo.setCompletedAt(LocalDateTime.now());
        return moRepository.save(mo);
    }
}
