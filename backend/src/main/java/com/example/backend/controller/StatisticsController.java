package com.example.backend.controller;

import com.example.backend.entity.SuccessfulService;
import com.example.backend.service.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/successful-services")
    public ResponseEntity<Map<String, Object>> getAllSuccessfulServices() {
        Map<String, Object> response = new HashMap<>();
        List<SuccessfulService> services = statisticsService.findAllSuccessfulServices();
        response.put("success", true);
        response.put("data", services);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyStats(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Integer regionId,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String region) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = statisticsService.getMonthlyStats(
                startDate, endDate, regionId, province, city, region);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-region")
    public ResponseEntity<Map<String, Object>> getStatsByRegion(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        List<Object> stats = statisticsService.getStatsByRegion(startDate, endDate);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/aggregate")
    public ResponseEntity<Map<String, Object>> aggregate(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String region) {
        Map<String, Object> response = new HashMap<>();

        if (province == null || province.isEmpty()) {
            response.put("success", true);
            response.put("data", List.of());
            return ResponseEntity.ok(response);
        }

        if (city == null || city.isEmpty()) {
            List<Map<String, Object>> stats = statisticsService.getAggregateByCity(
                    startDate, endDate, province);
            response.put("success", true);
            response.put("data", stats);
        } else {
            List<Map<String, Object>> stats = statisticsService.getAggregateByRegion(
                    startDate, endDate, province, city, region);
            response.put("success", true);
            response.put("data", stats);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/province-summary")
    public ResponseEntity<Map<String, Object>> provinceSummary(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = statisticsService.getProvinceSummary(startDate, endDate);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/service-type-summary")
    public ResponseEntity<Map<String, Object>> serviceTypeSummary(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = statisticsService.getServiceTypeSummary(startDate, endDate);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }
}
