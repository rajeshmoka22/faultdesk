package org.lta.faultservice.dto;

import org.lta.faultservice.entity.Station;

import java.util.UUID;

public record StationResponse(UUID id, String code, String name, String lineCode, String lineName) {
    public static StationResponse from(Station station){
        return new StationResponse(station.getId(), station.getCode(), station.getName(), station.getLineCode(), station.getLineName());
    }
}
