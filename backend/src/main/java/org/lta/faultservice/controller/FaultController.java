package org.lta.faultservice.controller;

import jakarta.validation.Valid;
import org.lta.faultservice.dto.*;
import org.lta.faultservice.entity.User;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Severity;
import org.lta.faultservice.security.CurrentUser;
import org.lta.faultservice.service.FaultService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/faults")
public class FaultController {
    private final FaultService faultService;
    public FaultController(FaultService faultService) {
        this.faultService = faultService;
    }
    @GetMapping
    public FaultPageResponse getFaults(
            @CurrentUser User currentUser,
            @RequestParam(required = false) FaultStatus status,
            @RequestParam(required=false) Severity severity,
            @RequestParam(required=false) UUID stationId,
            @PageableDefault(size=20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable
            ) {
        return FaultPageResponse.from(faultService.listFaults(currentUser, status, severity, stationId, pageable));
    }

    @GetMapping("/{id}")
    public FaultDetailResponse getFault(@CurrentUser User currentUser, @PathVariable Long faultId){
        return faultService.getFaultDetails(currentUser, faultId);
    }

    @PostMapping
    public FaultResponse createFault(@CurrentUser User currentUser, @RequestBody CreateFaultRequest createFaultRequest) {
        return faultService.createFault(currentUser, createFaultRequest);
    }

    @PatchMapping("/{id}/status")
    public FaultResponse updateFaultStatus(@CurrentUser User currentUser, @PathVariable Long faultId, @RequestBody StatusUpdateRequest statusUpdateRequest ) {
        return faultService.updateStatus(currentUser, faultId, statusUpdateRequest);
    }
}
