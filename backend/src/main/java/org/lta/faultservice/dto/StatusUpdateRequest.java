package org.lta.faultservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.lta.faultservice.enums.FaultStatus;

public record StatusUpdateRequest(
        @NotNull FaultStatus status,
        @Size(max = 5000) String note,
        @NotNull Integer version
        ) {};
