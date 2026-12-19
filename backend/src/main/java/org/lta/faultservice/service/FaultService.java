package org.lta.faultservice.service;

import org.lta.faultservice.dto.*;
import org.lta.faultservice.entity.Asset;
import org.lta.faultservice.entity.Fault;
import org.lta.faultservice.entity.FaultHistory;
import org.lta.faultservice.entity.User;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Role;
import org.lta.faultservice.enums.Severity;
import org.lta.faultservice.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class FaultService {
    private final FaultRepository faultRepository;
    private final FaultHistoryRepository faultHistoryRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    private final Map<FaultStatus, Set<FaultStatus>> ALLOWED_TRANSITIONS = Map.of(
            FaultStatus.OPEN,        Set.of(FaultStatus.ASSIGNED, FaultStatus.CLOSED),
            FaultStatus.ASSIGNED,    Set.of(FaultStatus.IN_PROGRESS),
            FaultStatus.IN_PROGRESS, Set.of(FaultStatus.RESOLVED),
            FaultStatus.RESOLVED,    Set.of(FaultStatus.CLOSED, FaultStatus.IN_PROGRESS),
            FaultStatus.CLOSED,      Set.of()
    );

    public FaultService(FaultRepository faultRepository, FaultHistoryRepository faultHistoryRepository, AssetRepository assetRepository, UserRepository userRepository) {
        this.faultRepository = faultRepository;
        this.faultHistoryRepository = faultHistoryRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FaultResponse createFault(User currentUser, CreateFaultRequest request) {
        requireReporter(currentUser, "Only reporters can report faults");
        Asset asset = assetRepository.findById(request.assetId().trim()).orElseThrow(() -> new RuntimeException("Asset Not Found"));
        Fault fault = new Fault(asset, currentUser, request.severity(), request.description());
        Fault savedFault = faultRepository.save(fault);
        faultHistoryRepository.save(new FaultHistory(savedFault, null, FaultStatus.OPEN, currentUser, ""));
        return FaultResponse.from(savedFault);
    }

    @Transactional(readOnly = true)
    public Page<FaultResponse> listFaults(
            User currentUser,
            FaultStatus status,
            Severity severity,
            UUID stationId,
            Pageable pageable
    ) {
        String scopedReporterId = currentUser.getRole() == Role.REPORTER ? currentUser.getId() : null;
        Specification<Fault> spec = Specification
                .where(FaultSpecifications.hasReporterId(scopedReporterId))
                .and(FaultSpecifications.hasSeverity(severity))
                .and(FaultSpecifications.hasStatus(status))
                .and(FaultSpecifications.hasStationId(stationId));
        return faultRepository.findAll(spec, pageable).map(FaultResponse::from);
    }

    @Transactional(readOnly = true)
    public FaultDetailResponse getFaultDetails(User currentUser, Long faultId) {
        Fault fault = loadFaultOrThrow(faultId);
        if(fault == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if(currentUser.getRole() == Role.REPORTER && !fault.getReporter().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reporters can only see the faults they reported");
        }

        List<FaultHistoryResponse> faultHistory = faultHistoryRepository
                .findByFaultIdOrderByCreatedAtAscIdAsc(faultId)
                .stream()
                .map(FaultHistoryResponse::from)
                .toList();
        return new FaultDetailResponse(FaultResponse.from(fault), faultHistory);
    }

    @Transactional
    public FaultResponse assignFault(User currentUser, Long faultId, AssignFaultRequest request) {
        // check role
        // verify version
        // verify if the request is open or in progress

        requireEngineer(currentUser, "Reporter cannot assign issues themselves");
        Fault fault = loadFaultOrThrow(faultId);
        verifyVersion(fault, request.version());
        if(fault.getStatus() == FaultStatus.CLOSED || fault.getStatus() == FaultStatus.RESOLVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot assign a closed or resolved fault");
        }

        User toBeAssignedUser = userRepository
                .findById(request.assigneeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        requireEngineer(toBeAssignedUser, "Only engineers can be assigned fault tickets");
        FaultStatus prevStatus = fault.getStatus();
        fault.assignTo(toBeAssignedUser);
        Fault savedFault = faultRepository.saveAndFlush(fault);
        faultHistoryRepository.save(new FaultHistory(savedFault, prevStatus, savedFault.getStatus(), currentUser, "Assigned to" + toBeAssignedUser.getName()));
        return FaultResponse.from(savedFault);
    }

    @Transactional
    public FaultResponse updateStatus(User currentUser, Long faultId, StatusUpdateRequest request) {
        requireEngineer(currentUser, "Reporter cannot update issues themselves");
        Fault fault = loadFaultOrThrow(faultId);
        verifyVersion(fault, request.version());
        FaultStatus prevStatus = fault.getStatus();
        if(!ALLOWED_TRANSITIONS.getOrDefault(prevStatus, Set.of()).contains(request.status())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid state");
        }
        String note = request.note() != null ? request.note().trim() : null;
        if(prevStatus == FaultStatus.OPEN && request.status() == FaultStatus.CLOSED && (note == null || note.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "closing open request needs a note");
        }
        fault.updateStatus(request.status());
        Fault savedFault = faultRepository.saveAndFlush(fault);
        faultHistoryRepository.save(new FaultHistory(savedFault, prevStatus, savedFault.getStatus(), currentUser, note));
        return FaultResponse.from(savedFault);
    }

    private Fault loadFaultOrThrow(Long faultId){
        return faultRepository.findById(faultId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fault Not Found"));
    }

    private void requireEngineer(User currentUser, String message) {
        if(currentUser.getRole() != Role.REPORTER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, message);
        }
    }

    private void requireReporter(User currentUser, String message) {
        if(currentUser.getRole() != Role.REPORTER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, message);
        }
    }

    private void verifyVersion(Fault fault, int expectedVersion){
        if(fault.getVersion() != expectedVersion) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stale data. Please refresh and try again");
        }
    }
}
