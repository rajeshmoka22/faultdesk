package org.lta.faultservice.repository;

import org.lta.faultservice.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StationRepository extends JpaRepository<Station, UUID> {
}
