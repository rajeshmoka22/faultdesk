package org.lta.faultservice.repository;

import org.lta.faultservice.entity.Fault;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Severity;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class FaultSpecifications {
    private FaultSpecifications() {
    }

    public static Specification<Fault> hasReporterId(String reporterId) {
        return (root, query, cb) -> reporterId == null ? null : cb.equal(root.get("reporter").get("id"), reporterId);
    }

    public static Specification<Fault> hasSeverity(Severity severity) {
        return (root, query, cb) -> severity == null? null: cb.equal(root.get("severity"), severity);
    }

    public static Specification<Fault> hasStatus(FaultStatus status) {
        return (root, query, cb) -> status == null ? null: cb.equal(root.get("status"), status);
    }

    public static Specification<Fault> hasStationId(UUID stationId) {
        return (root, query, cb) -> stationId == null ? null : cb.equal(root.get("asset").get("station").get("id"), stationId);
    }
}
