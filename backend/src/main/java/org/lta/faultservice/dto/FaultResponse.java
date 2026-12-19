package org.lta.faultservice.dto;

import org.lta.faultservice.entity.Fault;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Severity;

import java.time.Instant;

public record FaultResponse(Long faultId, String code, Severity severity, FaultStatus status, String description,
                            AssetResponse asset,
                            UserResponse reporter, UserResponse assignee, int version, Instant createdAt,
                            Instant updatedAt) {
    public static FaultResponse from(Fault f) {
        return new FaultResponse(
                f.getId(),
                f.getCode(),
                f.getSeverity(),
                f.getStatus(),
                f.getDescription(),
                AssetResponse.from(f.getAsset()),
                UserResponse.from(f.getReporter()),
                f.getAssignee() == null ? null : UserResponse.from(f.getAssignee()),
                f.getVersion(),
                f.getCreatedAt(),
                f.getUpdatedAt()
        );
    }
}
