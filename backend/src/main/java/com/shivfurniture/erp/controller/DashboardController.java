package com.shivfurniture.erp.controller;

import com.shivfurniture.erp.model.Product;
import com.shivfurniture.erp.model.SalesOrder;
import com.shivfurniture.erp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private ProductRepository productRepository;
    @Autowired private SalesOrderRepository salesOrderRepository;
    @Autowired private PurchaseOrderRepository purchaseOrderRepository;
    @Autowired private ManufacturingOrderRepository moRepository;
    @Autowired private InventoryLedgerRepository ledgerRepository;

    @GetMapping
    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalProducts", productRepository.count());
        summary.put("totalSalesOrders", salesOrderRepository.count());
        summary.put("totalPurchaseOrders", purchaseOrderRepository.count());
        summary.put("totalManufacturingOrders", moRepository.count());

        List<Product> lowStock = productRepository.findAll().stream()
                .filter(p -> p.getFreeToUseQuantity() < 10 && p.getSalesPrice() != null
                        && p.getSalesPrice().doubleValue() > 0)
                .collect(Collectors.toList());
        summary.put("lowStockCount", lowStock.size());
        summary.put("lowStockProducts", lowStock.stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("name", p.getName());
            m.put("freeToUse", p.getFreeToUseQuantity());
            return m;
        }).collect(Collectors.toList()));

        return summary;
    }

    /**
     * Returns sales counts grouped by month for the last 6 months.
     * Example response: [{"name":"Jan","sales":4},{"name":"Feb","sales":7}, ...]
     */
    @GetMapping("/sales-trend")
    public List<Map<String, Object>> getSalesTrend() {
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(5).withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0).withNano(0);

        List<SalesOrder> recentOrders = salesOrderRepository.findAll().stream()
                .filter(o -> o.getOrderDate() != null && o.getOrderDate().isAfter(sixMonthsAgo))
                .collect(Collectors.toList());

        // Build ordered list of last 6 months
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime month = LocalDateTime.now().minusMonths(i);
            String monthName = month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            int year = month.getYear();
            int monthNum = month.getMonthValue();

            long count = recentOrders.stream()
                    .filter(o -> o.getOrderDate().getYear() == year
                            && o.getOrderDate().getMonthValue() == monthNum)
                    .count();

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("name", monthName);
            entry.put("sales", count);
            trend.add(entry);
        }
        return trend;
    }
}

