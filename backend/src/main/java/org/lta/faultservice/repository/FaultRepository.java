package org.lta.faultservice.repository;

import jakarta.annotation.Nullable;
import org.lta.faultservice.entity.Fault;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface FaultRepository extends JpaRepository<Fault, Long>, JpaSpecificationExecutor<Fault> {
    Optional<Fault> findByCode(String code);

    @Override
    @EntityGraph(attributePaths = {"asset", "asset.station", "reporter", "assignee"})
    Page<Fault> findAll(@Nullable Specification<Fault> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"asset", "asset.station", "reporter", "assignee"})
    Optional<Fault> findWithDetailsById(Long id);
}
