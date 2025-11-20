package com.example.backend.controller;

import com.example.backend.entity.Region;
import com.example.backend.mapper.RegionMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/regions")
@CrossOrigin(origins = "*")
public class RegionController {

    private final RegionMapper regionMapper;

    public RegionController(RegionMapper regionMapper) {
        this.regionMapper = regionMapper;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRegions() {
        Map<String, Object> response = new HashMap<>();
        List<Region> regions = regionMapper.findAll();
        response.put("success", true);
        response.put("data", regions);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/province/{province}")
    public ResponseEntity<Map<String, Object>> getRegionsByProvince(@PathVariable String province) {
        Map<String, Object> response = new HashMap<>();
        List<Region> regions = regionMapper.findByProvince(province);
        response.put("success", true);
        response.put("data", regions);
        return ResponseEntity.ok(response);
    }
}


