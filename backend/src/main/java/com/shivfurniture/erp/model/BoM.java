package com.shivfurniture.erp.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "boms")
public class BoM {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @OneToMany(mappedBy = "bom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoMItem> items;

    public BoM() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public List<BoMItem> getItems() { return items; }
    public void setItems(List<BoMItem> items) { this.items = items; }
}
