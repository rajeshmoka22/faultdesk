package org.lta.faultservice.repository;

import org.lta.faultservice.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, String> {
    List<Asset> findByStationId(String stationId);
}
