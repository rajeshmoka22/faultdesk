package org.lta.faultservice.dto;

import org.lta.faultservice.entity.Asset;
import org.lta.faultservice.entity.Station;

import java.util.UUID;

public record AssetResponse(String id, UUID stationId, String stationCode, String stationName, String assetType,
                            String description) {
    public static AssetResponse from(Asset a) {
        Station s = a.getStation();
        return new AssetResponse(a.getId(), s.getId(), s.getCode(), s.getName(), a.getAssetType(), a.getDescription());
    }
}
