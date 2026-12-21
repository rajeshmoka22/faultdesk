package org.lta.faultservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lta.faultservice.entity.Asset;
import org.lta.faultservice.entity.Fault;
import org.lta.faultservice.entity.FaultHistory;
import org.lta.faultservice.entity.Station;
import org.lta.faultservice.entity.User;
import org.lta.faultservice.enums.FaultStatus;
import org.lta.faultservice.enums.Role;
import org.lta.faultservice.enums.Severity;
import org.lta.faultservice.repository.AssetRepository;
import org.lta.faultservice.repository.FaultHistoryRepository;
import org.lta.faultservice.repository.FaultRepository;
import org.lta.faultservice.repository.StationRepository;
import org.lta.faultservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FaultConcurrencyAndLifecycleIntegrationTest {
    private static final String REPORTER_A = "TEST-REP-A";
    private static final String REPORTER_B = "TEST-REP-B";
    private static final String ENGINEER_A = "TEST-ENG-A";
    private static final String ENGINEER_B = "TEST-ENG-B";
    private static final String FAULTS_URL = "/api/v1/faults";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FaultRepository faultRepository;

    @Autowired
    private FaultHistoryRepository faultHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private AssetRepository assetRepository;

    private String assetId;

    @BeforeEach
    void setUpReferenceData() {
        ensureUser(REPORTER_A, "Reporter A", Role.REPORTER);
        ensureUser(REPORTER_B, "Reporter B", Role.REPORTER);
        ensureUser(ENGINEER_A, "Engineer A", Role.ENGINEER);
        ensureUser(ENGINEER_B, "Engineer B", Role.ENGINEER);

        Station station = stationRepository.save(new Station(
            null, "Test Station", "TST", "TEST", "Test Line"
        ));
        assetId = "TEST-ASSET-" + UUID.randomUUID();
        assetRepository.save(new Asset(assetId, station, "SIGNAL", "Test signal"));
    }

    @Test
    void assigningFaultPersistsFaultAndExactlyOneHistoryEntry() throws Exception {
        Fault fault = createFault(REPORTER_A);

        mockMvc.perform(patch(FAULTS_URL + "/{id}/assign", fault.getId())
                        .header("X-User-Id", ENGINEER_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignRequest(ENGINEER_A, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.version").value(1));

        Fault persisted = faultRepository.findById(fault.getId()).orElseThrow();
        List<FaultHistory> history = faultHistoryRepository.findByFaultIdOrderByCreatedAtAscIdAsc(fault.getId());

        assertEquals(FaultStatus.ASSIGNED, persisted.getStatus());
        assertEquals(1, persisted.getVersion());
        assertEquals(1, history.size());
        assertEquals(FaultStatus.OPEN, history.getFirst().getFromStatus());
        assertEquals(FaultStatus.ASSIGNED, history.getFirst().getToStatus());
        assertEquals(ENGINEER_A, history.getFirst().getChangedBy().getId());
        assertEquals("Assigned to Engineer A", history.getFirst().getNote());
    }

    @Test
    void invalidRequestBodyReturnsProblemDetailWithFieldErrors() throws Exception {
        mockMvc.perform(post(FAULTS_URL)
                        .header("X-User-Id", REPORTER_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    void invalidTransitionsReturnProblemDetailAndLeaveDatabaseUnchanged() throws Exception {
        Fault fault = createFault(REPORTER_A);
        int historyCountBefore = faultHistoryRepository.findByFaultIdOrderByCreatedAtAscIdAsc(fault.getId()).size();

        assertBadRequest(fault, statusRequest("RESOLVED", "", 0));
        assertUnchanged(fault.getId(), historyCountBefore);

        assertBadRequest(fault, statusRequest("CLOSED", "   ", 0));
        assertUnchanged(fault.getId(), historyCountBefore);
    }

    @Test
    void staleConcurrentEditReturnsConflictWithoutOverwritingFirstEngineer() throws Exception {
        Fault fault = createFault(REPORTER_A);

        mockMvc.perform(patch(FAULTS_URL + "/{id}/assign", fault.getId())
                        .header("X-User-Id", ENGINEER_A)
                        .contentType(MediaType.APPLICATION_JSON)
                .content(assignRequest(ENGINEER_A, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(patch(FAULTS_URL + "/{id}/status", fault.getId())
                        .header("X-User-Id", ENGINEER_B)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequest("IN_PROGRESS", "Engineer B stale update", 0)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409));

        Fault persisted = faultRepository.findById(fault.getId()).orElseThrow();
        List<FaultHistory> history = faultHistoryRepository.findByFaultIdOrderByCreatedAtAscIdAsc(fault.getId());

        assertEquals(FaultStatus.ASSIGNED, persisted.getStatus());
        assertEquals(1, persisted.getVersion());
        assertEquals(1, history.size());
        assertEquals(ENGINEER_A, history.getFirst().getChangedBy().getId());
        assertEquals("Assigned to Engineer A", history.getFirst().getNote());
        assertTrue(history.stream().noneMatch(entry -> ENGINEER_B.equals(entry.getChangedBy().getId())));
    }

    @Test
    void reporterCannotUpdateStatusAndOnlyListsOwnFaults() throws Exception {
        Fault ownFault = createFault(REPORTER_A);
        Fault otherReportersFault = createFault(REPORTER_B);

        mockMvc.perform(patch(FAULTS_URL + "/{id}/status", ownFault.getId())
                        .header("X-User-Id", REPORTER_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequest("ASSIGNED", "Not allowed", 0)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get(FAULTS_URL).header("X-User-Id", REPORTER_A))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faults[*].code").value(hasItem(ownFault.getCode())))
                .andExpect(jsonPath("$.faults[*].code").value(not(hasItem(otherReportersFault.getCode()))));
    }

    private void assertBadRequest(Fault fault, String requestBody) throws Exception {
        mockMvc.perform(patch(FAULTS_URL + "/{id}/status", fault.getId())
                        .header("X-User-Id", ENGINEER_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }

    private void assertUnchanged(Long faultId, int initialHistoryCount) {
        Fault persisted = faultRepository.findById(faultId).orElseThrow();
        assertEquals(FaultStatus.OPEN, persisted.getStatus());
        assertEquals(0, persisted.getVersion());
        assertEquals(initialHistoryCount,
                faultHistoryRepository.findByFaultIdOrderByCreatedAtAscIdAsc(faultId).size());
    }

    private Fault createFault(String reporterId) {
        String code = "TEST-" + UUID.randomUUID();
        jdbcTemplate.update("""
                insert into faults (code, severity, status, description, asset_id, reporter_id, version, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, current_timestamp, current_timestamp)
                """, code, Severity.HIGH.name(), FaultStatus.OPEN.name(), "Test fault", assetId, reporterId, 0);

        Fault fault = faultRepository.findByCode(code).orElseThrow();
        assertNotNull(fault.getId());
        return fault;
    }

    private void ensureUser(String id, String name, Role role) {
        userRepository.findById(id).orElseGet(() -> userRepository.save(new User(id, name, role)));
    }

    private String statusRequest(String status, String note, int version) {
        return "{\"status\":\"" + status + "\",\"note\":\"" + note + "\",\"version\":" + version + "}";
    }

    private String assignRequest(String assigneeId, int version) {
        return "{\"assigneeId\":\"" + assigneeId + "\",\"version\":" + version + "}";
    }
}