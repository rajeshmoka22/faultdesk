package org.lta.faultservice.entity;

import jakarta.persistence.*;
import org.lta.faultservice.enums.FaultStatus;

import java.time.Instant;

@Entity
@Table(name="fault_history")
public class FaultHistory {

//    fault_id    bigint      not null references faults (id),
//    from_status varchar(20) null,
//    to_status   varchar(20) not null,
//    changed_by  varchar(50) not null references users (id),
//    note        text null check (length(note) <= 50000),
//    created_at  timestamptz not null default now(),

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="fault_id", nullable = false)
    private Fault fault;

    @Enumerated(EnumType.STRING)
    @Column(name="from_status", length=20, nullable = false, updatable = false)
    private FaultStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name="to_status", length=20, nullable = false, updatable = false)
    private FaultStatus toStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="changed_by", nullable = false, updatable = false)
    private User changedBy;

    @Column(name="note", columnDefinition = "text", updatable = false)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected FaultHistory() {}

    public FaultHistory(Fault fault, FaultStatus fromStatus, FaultStatus toStatus, User changedBy, String note) {
        this.fault = fault;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.note = note;
    }

    @PrePersist
    void onCreate() {
        if(createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public Fault getFault() { return fault; }
    public FaultStatus getFromStatus() { return fromStatus; }
    public FaultStatus getToStatus() { return toStatus; }
    public User getChangedBy() { return changedBy; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
