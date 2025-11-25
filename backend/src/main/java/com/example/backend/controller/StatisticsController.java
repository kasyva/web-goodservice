package com.example.backend.controller;

import com.example.backend.entity.SuccessfulService;
import com.example.backend.mapper.SuccessfulServiceMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    private final SuccessfulServiceMapper successfulServiceMapper;

    public StatisticsController(SuccessfulServiceMapper successfulServiceMapper) {
        this.successfulServiceMapper = successfulServiceMapper;
    }

    @GetMapping("/successful-services")
    public ResponseEntity<Map<String, Object>> getAllSuccessfulServices() {
        Map<String, Object> response = new HashMap<>();
        List<SuccessfulService> services = successfulServiceMapper.findAll();
        response.put("success", true);
        response.put("data", services);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyStats(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Integer regionId) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = successfulServiceMapper.getMonthlyStats(startDate, endDate, regionId);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-region")
    public ResponseEntity<Map<String, Object>> getStatsByRegion(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        List<Object> stats = successfulServiceMapper.getStatsByRegion(startDate, endDate);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }
}


