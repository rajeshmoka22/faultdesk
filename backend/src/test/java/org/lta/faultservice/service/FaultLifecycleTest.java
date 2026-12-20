package org.lta.faultservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.exception.InvalidFaultOperationException;
import org.springframework.http.HttpStatus;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FaultLifecycleTest {

    @ParameterizedTest
    @MethodSource("validTransitions")
    void acceptsEveryValidTransition(FaultStatus from, FaultStatus to, String note) {
        assertDoesNotThrow(() -> FaultLifecycle.validateTransition(from, to, note));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> validTransitions() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.OPEN, FaultStatus.ASSIGNED, null),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.OPEN, FaultStatus.CLOSED, "Duplicate report"),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.ASSIGNED, FaultStatus.IN_PROGRESS, null),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.IN_PROGRESS, FaultStatus.RESOLVED, null),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.RESOLVED, FaultStatus.CLOSED, null),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.RESOLVED, FaultStatus.IN_PROGRESS, null)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidTransitions")
    void rejectsEveryInvalidTransition(FaultStatus from, FaultStatus to) {
        InvalidFaultOperationException exception = assertThrows(
            InvalidFaultOperationException.class,
                () -> FaultLifecycle.validateTransition(from, to, "reason")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> invalidTransitions() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.OPEN, FaultStatus.IN_PROGRESS),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.OPEN, FaultStatus.RESOLVED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.ASSIGNED, FaultStatus.RESOLVED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.ASSIGNED, FaultStatus.CLOSED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.IN_PROGRESS, FaultStatus.CLOSED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.IN_PROGRESS, FaultStatus.ASSIGNED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.CLOSED, FaultStatus.OPEN),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.CLOSED, FaultStatus.ASSIGNED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.CLOSED, FaultStatus.IN_PROGRESS),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.CLOSED, FaultStatus.RESOLVED),
                org.junit.jupiter.params.provider.Arguments.of(FaultStatus.CLOSED, FaultStatus.CLOSED)
        );
    }

    @Test
    void rejectsClosingOpenFaultWithoutANote() {
        InvalidFaultOperationException exception = assertThrows(
            InvalidFaultOperationException.class,
                () -> FaultLifecycle.validateTransition(FaultStatus.OPEN, FaultStatus.CLOSED, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void rejectsClosingOpenFaultWithBlankNote() {
        InvalidFaultOperationException exception = assertThrows(
            InvalidFaultOperationException.class,
            () -> FaultLifecycle.validateTransition(FaultStatus.OPEN, FaultStatus.CLOSED, " \t ")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}