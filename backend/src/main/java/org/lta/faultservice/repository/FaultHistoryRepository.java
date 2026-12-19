package org.lta.faultservice.repository;

import org.lta.faultservice.entity.FaultHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaultHistoryRepository extends JpaRepository<FaultHistory, Long> {
   @EntityGraph(attributePaths = {"changedBy"})
   List<FaultHistory> findByFaultIdOrderByCreatedAtAscIdAsc(Long faultId);
}
