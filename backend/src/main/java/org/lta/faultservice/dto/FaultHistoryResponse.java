package org.lta.faultservice.dto;

import org.lta.faultservice.entity.FaultHistory;
import org.lta.faultservice.enums.FaultStatus;

import java.time.Instant;

public record FaultHistoryResponse(
        Long id,
        FaultStatus fromStatus,
        FaultStatus toStatus,
        UserResponse changedBy,
        String note,
        Instant createdAt
) {
    public static FaultHistoryResponse from(FaultHistory fh) {
        return new FaultHistoryResponse(
                fh.getId(),
                fh.getFromStatus(),
                fh.getToStatus(),
                UserResponse.from(fh.getChangedBy()),
                fh.getNote(),
                fh.getCreatedAt()
        );
    }
}
