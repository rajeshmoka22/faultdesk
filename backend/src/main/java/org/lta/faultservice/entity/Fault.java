package org.lta.faultservice.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Severity;

import java.time.Instant;

@Entity
@Table(name="faults")
public class Fault {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Generated(event= EventType.INSERT)
    @Column(name="code", columnDefinition="text", nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name="status", length=20, nullable = false)
    private FaultStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name="severity", length=20, nullable = false)
    private Severity severity;

    @Column(name = "description", columnDefinition = "text", nullable = false)
    private String description;

    @ManyToOne(fetch=FetchType.LAZY, optional = false)
    @JoinColumn(name="asset_id", nullable = false)
    private Asset asset;

    @ManyToOne(fetch=FetchType.LAZY, optional = false)
    @JoinColumn(name="reporter_id", nullable = false)
    private User reporter;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="assignee_id")
    private User assignee;

    @Version
    @Column(name="version", nullable = false)
    private int version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Fault() {}

    public Fault(Asset asset, User reporter, Severity severity, String description) {
        this.asset = asset;
        this.reporter = reporter;
        this.description = description;
        this.severity = severity;
        this.status = FaultStatus.OPEN;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    @PreUpdate
    void onUpdate() {
        if(updatedAt == null) {
            updatedAt = Instant.now();
        }
    }

    public void assignTo(User engineer){
        this.assignee = engineer;
        if(this.status == FaultStatus.OPEN) {
            this.status = FaultStatus.ASSIGNED;
        }
    }

    public void updateStatus(FaultStatus newStatus) {
        this.status = newStatus;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public Severity getSeverity() { return severity; }
    public FaultStatus getStatus() { return status; }
    public String getDescription() { return description; }
    public Asset getAsset() { return asset; }
    public User getReporter() { return reporter; }
    public User getAssignee() { return assignee; }
    public int getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
