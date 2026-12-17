package com.flowershop.staff.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    private Short id;
    @Enumerated(EnumType.STRING)
    private RoleName name;

    protected Role() {}

    public Short getId() { return id; }
    public RoleName getName() { return name; }
}
