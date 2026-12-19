package org.lta.faultservice.repository;

import org.lta.faultservice.entity.Fault;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface FaultRepository extends JpaRepository<Fault, Long>, JpaSpecificationExecutor<Fault> {
    Optional<Fault> findByCode(String code);
}
