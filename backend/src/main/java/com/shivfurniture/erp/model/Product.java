package com.shivfurniture.erp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private BigDecimal salesPrice;

    @Column(nullable = false)
    private BigDecimal costPrice;

    @Column(nullable = false)
    private Integer onHandQuantity = 0;

    @Column(nullable = false)
    private Integer reservedQuantity = 0;

    @Enumerated(EnumType.STRING)
    private ProcurementStrategy procurementStrategy;

    @Enumerated(EnumType.STRING)
    private ProcurementType procurementType;

    public Product() {}

    public Integer getFreeToUseQuantity() {
        return onHandQuantity - reservedQuantity;
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getSalesPrice() { return salesPrice; }
    public void setSalesPrice(BigDecimal salesPrice) { this.salesPrice = salesPrice; }

    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }

    public Integer getOnHandQuantity() { return onHandQuantity; }
    public void setOnHandQuantity(Integer onHandQuantity) { this.onHandQuantity = onHandQuantity; }

    public Integer getReservedQuantity() { return reservedQuantity; }
    public void setReservedQuantity(Integer reservedQuantity) { this.reservedQuantity = reservedQuantity; }

    public ProcurementStrategy getProcurementStrategy() { return procurementStrategy; }
    public void setProcurementStrategy(ProcurementStrategy procurementStrategy) { this.procurementStrategy = procurementStrategy; }

    public ProcurementType getProcurementType() { return procurementType; }
    public void setProcurementType(ProcurementType procurementType) { this.procurementType = procurementType; }

    public enum ProcurementStrategy { MTS, MTO }
    public enum ProcurementType { MANUFACTURING, PURCHASE }
}
