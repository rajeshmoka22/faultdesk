package org.lta.faultservice.controller;

import org.lta.faultservice.dto.AssetResponse;
import org.lta.faultservice.dto.StationResponse;
import org.lta.faultservice.dto.UserResponse;
import org.lta.faultservice.service.LookupService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lookup")
public class LookupController {
    private final LookupService lookupService;
    public LookupController(LookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping("/users")
    public List<UserResponse> getUsers(){
        return lookupService.getUsers();
    }

    @GetMapping("/stations")
    public List<StationResponse> getStations(){
        return lookupService.getStations();
    }

    @GetMapping("/assets")
    public List<AssetResponse> getAssets(@RequestParam(required=false) UUID stationId){
        return lookupService.getAssets(stationId);
    }
}
