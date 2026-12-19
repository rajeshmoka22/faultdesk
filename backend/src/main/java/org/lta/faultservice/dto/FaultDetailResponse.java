package org.lta.faultservice.dto;

import java.util.List;

public record FaultDetailResponse(
        FaultResponse fault,
        List<FaultHistoryResponse> history
) {}
