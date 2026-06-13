package com.shivfurniture.erp.service;

import com.shivfurniture.erp.model.InventoryLedger;
import com.shivfurniture.erp.model.PurchaseOrder;
import com.shivfurniture.erp.model.PurchaseOrderLine;
import com.shivfurniture.erp.repository.PurchaseOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseOrderService {

    @Autowired
    private PurchaseOrderRepository poRepository;

    @Autowired
    private InventoryService inventoryService;

    @Transactional
    public PurchaseOrder receiveOrder(Long poId) {
        PurchaseOrder po = poRepository.findById(poId)
                .orElseThrow(() -> new RuntimeException("PO not found"));

        if (po.getStatus() != PurchaseOrder.PurchaseStatus.CONFIRMED) {
            throw new RuntimeException("Only confirmed POs can be received");
        }

        for (PurchaseOrderLine line : po.getLines()) {
            inventoryService.addStock(line.getProduct(), line.getQuantity(),
                    InventoryLedger.MovementType.PURCHASE_RECEIPT, po.getOrderNumber());
        }

        po.setStatus(PurchaseOrder.PurchaseStatus.RECEIVED);
        return poRepository.save(po);
    }
}
