package org.lta.faultservice.service;

import org.lta.faultservice.dto.AssetResponse;
import org.lta.faultservice.dto.StationResponse;
import org.lta.faultservice.dto.UserResponse;
import org.lta.faultservice.entity.Asset;
import org.lta.faultservice.repository.AssetRepository;
import org.lta.faultservice.repository.StationRepository;
import org.lta.faultservice.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class LookupService {
    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final StationRepository stationRepository;

    public LookupService(UserRepository userRepository, AssetRepository assetRepository, StationRepository stationRepository) {
        this.userRepository = userRepository;
        this.assetRepository = assetRepository;
        this.stationRepository = stationRepository;
    }

    public List<UserResponse> getUsers(){
        return userRepository.findAll(Sort.by("role", "name"))
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    public List<StationResponse> getStations(){
        return stationRepository.findAll(Sort.by("code"))
                .stream()
                .map(StationResponse::from)
                .toList();
    }

    public List<AssetResponse> getAssets(UUID stationId){
        List<Asset> assets = stationId != null
                ? assetRepository.findByStationIdOrderByIdAsc(stationId)
                : assetRepository.findAll(Sort.by("id"));
        return assets.stream()
                .map(AssetResponse::from)
                .toList();
    }
}
