package org.lta.faultservice.dto;

import jakarta.validation.constraints.NotNull;

public record AssignFaultRequest(
        @NotNull String assigneeId,
        @NotNull Integer version
) {
}
