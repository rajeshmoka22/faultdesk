package org.lta.faultservice.entity;

import jakarta.persistence.*;
import org.lta.faultservice.enums.Role;

import java.time.Instant;

@Entity
@Table(name="users")
public class User {
    @Id
    @Column(name="id", length=50, nullable=false)
    private String id;

    @Column(name="name", length=100, nullable=false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name="role", length=10, nullable=false)
    private Role role;

    @Column(name="created_at", nullable=false, updatable = false)
    private Instant createdAt;

    protected User() {}

    public User(String id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    @PrePersist
    void onCreate(){
        if(this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Role getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }
}
