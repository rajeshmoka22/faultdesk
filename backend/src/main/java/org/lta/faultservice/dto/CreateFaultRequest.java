package org.lta.faultservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.lta.faultservice.enums.Severity;

public record CreateFaultRequest (
        @NotBlank String assetId,
        @NotBlank @Size(max=50000) String description,
        @NotNull Severity severity
){};
