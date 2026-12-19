package org.lta.faultservice.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name="assets")
public class Asset {
    @Id
    @Column(name="id", nullable = false, updatable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="station_id", nullable = false)
    private Station station;

    @Column(name="asset_type", length=50, nullable = false)
    private String assetType;

    @Column(name="description", length=200, nullable = false)
    private String description;

    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Asset() {}

    public Asset(String id, Station station, String assetType, String description) {
        this.id = id;
        this.station = station;
        this.assetType = assetType;
        this.description = description;
    }

    @PrePersist
    void onCreate(){
        if(createdAt == null){
            createdAt = Instant.now();
        }
    }

    public String getId() {return id;}
    public Station getStation() {return station;}
    public String getAssetType() {return assetType;}
    public String getDescription() {return description;}
    public Instant getCreatedAt() {return createdAt;}
}
