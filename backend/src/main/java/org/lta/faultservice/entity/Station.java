package org.lta.faultservice.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="stations")
public class Station {

    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    @Column(name="id", nullable = false, updatable = false)
    private UUID id;

    @Column(name="name", length=50, nullable = false)
    private String name;

    @Column(name="code", length=16, nullable = false)
    private String code;

    @Column(name="line_code", length=50, nullable = false)
    private String lineCode;

    @Column(name="line_name", length=50, nullable = false)
    private String lineName;

    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Station() {}

    public Station(UUID id, String name, String code, String lineCode, String lineName) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.lineCode = lineCode;
        this.lineName = lineName;
    }

    @PrePersist
    void onCreate(){
        if(createdAt == null){
            createdAt = Instant.now();
        }
    }

    public UUID getId() {return id;}
    public String getName() {return name;}
    public String getCode() {return code;}
    public String getLineCode() {return lineCode;}
    public String getLineName() {return lineName;}
    public Instant getCreatedAt() {return createdAt;}
}