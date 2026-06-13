package com.shivfurniture.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "bom_items")
public class BoMItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bom_id", nullable = false)
    @JsonIgnore
    private BoM bom;

    @ManyToOne
    @JoinColumn(name = "component_id", nullable = false)
    private Product component;

    @Column(nullable = false)
    private Integer quantity;

    public BoMItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BoM getBom() { return bom; }
    public void setBom(BoM bom) { this.bom = bom; }

    public Product getComponent() { return component; }
    public void setComponent(Product component) { this.component = component; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
