package org.lta.faultservice.repository;

import org.lta.faultservice.entity.Asset;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<Asset, String> {
    @Override
    @EntityGraph(attributePaths = "station")
    List<Asset> findAll(Sort sort);

    @EntityGraph(attributePaths = "station")
    List<Asset> findByStationIdOrderByIdAsc(UUID stationId);
}
