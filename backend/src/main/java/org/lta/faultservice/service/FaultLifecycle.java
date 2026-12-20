package org.lta.faultservice.service;

import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.exception.InvalidFaultOperationException;

import java.util.Map;
import java.util.Set;

public final class FaultLifecycle {
    private static final Map<FaultStatus, Set<FaultStatus>> ALLOWED_TRANSITIONS = Map.of(
            FaultStatus.OPEN, Set.of(FaultStatus.ASSIGNED, FaultStatus.CLOSED),
            FaultStatus.ASSIGNED, Set.of(FaultStatus.IN_PROGRESS),
            FaultStatus.IN_PROGRESS, Set.of(FaultStatus.RESOLVED),
            FaultStatus.RESOLVED, Set.of(FaultStatus.CLOSED, FaultStatus.IN_PROGRESS),
            FaultStatus.CLOSED, Set.of()
    );

    private FaultLifecycle() {
    }

    public static void validateTransition(FaultStatus from, FaultStatus to, String note) {
        if (!ALLOWED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to)) {
            throw new InvalidFaultOperationException("Invalid state transition");
        }

        if (from == FaultStatus.OPEN && to == FaultStatus.CLOSED && (note == null || note.isBlank())) {
            throw new InvalidFaultOperationException("closing open request needs a note");
        }
    }
}