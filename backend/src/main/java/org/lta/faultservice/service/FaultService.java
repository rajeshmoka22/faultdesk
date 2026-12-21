package org.lta.faultservice.service;

import org.lta.faultservice.dto.*;
import org.lta.faultservice.entity.Asset;
import org.lta.faultservice.entity.Fault;
import org.lta.faultservice.entity.FaultHistory;
import org.lta.faultservice.entity.User;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Role;
import org.lta.faultservice.enums.Severity;
import org.lta.faultservice.exception.AssetNotFoundException;
import org.lta.faultservice.exception.ForbiddenOperationException;
import org.lta.faultservice.exception.FaultNotFoundException;
import org.lta.faultservice.exception.InvalidFaultOperationException;
import org.lta.faultservice.exception.StaleFaultException;
import org.lta.faultservice.exception.UserNotFoundException;
import org.lta.faultservice.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FaultService {
    private final FaultRepository faultRepository;
    private final FaultHistoryRepository faultHistoryRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    public FaultService(FaultRepository faultRepository, FaultHistoryRepository faultHistoryRepository, AssetRepository assetRepository, UserRepository userRepository) {
        this.faultRepository = faultRepository;
        this.faultHistoryRepository = faultHistoryRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FaultResponse createFault(User currentUser, CreateFaultRequest request) {
        requireReporter(currentUser, "Only reporters can report faults");
        Asset asset = assetRepository.findById(request.assetId().trim()).orElseThrow(AssetNotFoundException::new);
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
        if(currentUser.getRole() == Role.REPORTER && !fault.getReporter().getId().equals(currentUser.getId())) {
            throw new ForbiddenOperationException("Reporters can only see the faults they reported");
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
        requireEngineer(currentUser, "Reporter cannot assign issues");
        Fault fault = loadFaultOrThrow(faultId);
        verifyVersion(fault, request.version());
        if(fault.getStatus() == FaultStatus.CLOSED || fault.getStatus() == FaultStatus.RESOLVED) {
            throw new InvalidFaultOperationException("Cannot assign a closed or resolved fault");
        }

        User toBeAssignedUser = userRepository
                .findById(request.assigneeId())
            .orElseThrow(UserNotFoundException::new);
        requireEngineer(toBeAssignedUser, "Only engineers can be assigned fault tickets");
        FaultStatus prevStatus = fault.getStatus();
        fault.assignTo(toBeAssignedUser);
        Fault savedFault = faultRepository.saveAndFlush(fault);
        faultHistoryRepository.save(new FaultHistory(savedFault, prevStatus, savedFault.getStatus(), currentUser, "Assigned to " + toBeAssignedUser.getName()));
        return FaultResponse.from(savedFault);
    }

    @Transactional
    public FaultResponse updateStatus(User currentUser, Long faultId, StatusUpdateRequest request) {
        requireEngineer(currentUser, "Reporter cannot update issues themselves");
        Fault fault = loadFaultOrThrow(faultId);
        verifyVersion(fault, request.version());
        if (request.status() == FaultStatus.ASSIGNED && fault.getAssignee() == null) {
            throw new InvalidFaultOperationException(
                    "Cannot move fault to ASSIGNED without an assignee."
            );
        }
        FaultStatus prevStatus = fault.getStatus();
        String note = request.note() != null ? request.note().trim() : null;
        FaultLifecycle.validateTransition(prevStatus, request.status(), note);
        fault.updateStatus(request.status());
        Fault savedFault = faultRepository.saveAndFlush(fault);
        faultHistoryRepository.save(new FaultHistory(savedFault, prevStatus, savedFault.getStatus(), currentUser, note));
        return FaultResponse.from(savedFault);
    }

    private Fault loadFaultOrThrow(Long faultId){
        return faultRepository.findById(faultId).orElseThrow(FaultNotFoundException::new);
    }

    private void requireEngineer(User currentUser, String message) {
        if(currentUser.getRole() != Role.ENGINEER) {
            throw new ForbiddenOperationException(message);
        }
    }

    private void requireReporter(User currentUser, String message) {
        if(currentUser.getRole() != Role.REPORTER) {
            throw new ForbiddenOperationException(message);
        }
    }

    private void verifyVersion(Fault fault, int expectedVersion){
        if(fault.getVersion() != expectedVersion) {
            throw new StaleFaultException();
        }
    }
}
