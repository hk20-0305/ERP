package com.shivfurniture.erp.service;

import com.shivfurniture.erp.model.*;
import com.shivfurniture.erp.repository.ManufacturingOrderRepository;
import com.shivfurniture.erp.repository.PurchaseOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.UUID;

@Service
public class ProcurementService {

    @Autowired
    private ManufacturingOrderRepository moRepository;

    @Autowired
    private PurchaseOrderRepository poRepository;

    @Transactional
    public void triggerProcurement(Product product, Integer quantity) {
        if (product.getProcurementType() == Product.ProcurementType.MANUFACTURING) {
            createManufacturingOrder(product, quantity);
        } else {
            createPurchaseOrder(product, quantity);
        }
    }

    private void createManufacturingOrder(Product product, Integer quantity) {
        ManufacturingOrder mo = new ManufacturingOrder();
        mo.setOrderNumber("MO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        mo.setProduct(product);
        mo.setQuantity(quantity);
        mo.setStatus(ManufacturingOrder.ManufacturingStatus.DRAFT);
        moRepository.save(mo);
    }

    private void createPurchaseOrder(Product product, Integer quantity) {
        PurchaseOrder po = new PurchaseOrder();
        po.setOrderNumber("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        po.setVendorName("Default Vendor");
        po.setStatus(PurchaseOrder.PurchaseStatus.DRAFT);

        PurchaseOrderLine line = new PurchaseOrderLine();
        line.setPurchaseOrder(po);
        line.setProduct(product);
        line.setQuantity(quantity);

        po.setLines(Collections.singletonList(line));
        poRepository.save(po);
    }
}
