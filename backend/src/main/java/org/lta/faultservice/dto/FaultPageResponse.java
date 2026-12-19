package org.lta.faultservice.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record FaultPageResponse(
        List<FaultResponse> faults,
        Pagination pagination
) {
    public static FaultPageResponse from(Page<FaultResponse> page) {
        return new FaultPageResponse(
                page.getContent(),
                Pagination.from(page)
        );
    }
}
