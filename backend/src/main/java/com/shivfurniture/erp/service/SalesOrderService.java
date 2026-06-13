package com.shivfurniture.erp.service;

import com.shivfurniture.erp.model.InventoryLedger;
import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.model.SalesOrder;
import com.shivfurniture.erp.model.SalesOrderLine;
import com.shivfurniture.erp.repository.SalesOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalesOrderService {

    @Autowired
    private SalesOrderRepository salesOrderRepository;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ProcurementService procurementService;

    @Transactional
    public SalesOrder confirmOrder(Long orderId) {
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != SalesOrder.OrderStatus.DRAFT) {
            throw new RuntimeException("Order is already confirmed or delivered");
        }

        for (SalesOrderLine line : order.getLines()) {
            Product product = line.getProduct();
            int required = line.getQuantity();
            int available = product.getFreeToUseQuantity();

            if (available >= required) {
                inventoryService.reserveStock(product, required);
            } else {
                if (available > 0) {
                    inventoryService.reserveStock(product, available);
                }
                int shortage = required - available;
                procurementService.triggerProcurement(product, shortage);
            }
        }

        order.setStatus(SalesOrder.OrderStatus.CONFIRMED);
        return salesOrderRepository.save(order);
    }

    @Transactional
    public SalesOrder deliverOrder(Long orderId) {
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != SalesOrder.OrderStatus.CONFIRMED) {
            throw new RuntimeException("Only confirmed orders can be delivered");
        }

        for (SalesOrderLine line : order.getLines()) {
            Product product = line.getProduct();
            inventoryService.consumeStock(product, line.getQuantity(),
                    InventoryLedger.MovementType.SALES_DELIVERY, order.getOrderNumber());
            inventoryService.releaseReservation(product, line.getQuantity());
        }

        order.setStatus(SalesOrder.OrderStatus.DELIVERED);
        return salesOrderRepository.save(order);
    }
}
