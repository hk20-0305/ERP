package com.shivfurniture.erp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ERole name;

    public Role() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ERole getName() { return name; }
    public void setName(ERole name) { this.name = name; }

    public enum ERole {
        ROLE_ADMIN, ROLE_SALES, ROLE_PURCHASE,
        ROLE_MANUFACTURING, ROLE_INVENTORY, ROLE_OWNER
    }
}
