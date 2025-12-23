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
            @RequestParam(required = false) Integer regionId,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String region) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = successfulServiceMapper.getMonthlyStats(startDate, endDate, regionId, province, city, region);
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

    // 聚合接口：
    // - 仅选省（有 province, 无 city）：按市 x 服务类型 返回笛卡尔并补零
    // - 选到市（有 province, city）：按区 x 服务类型 返回笛卡尔并补零；若 region 不为空，则仅该区
    @GetMapping("/aggregate")
    public ResponseEntity<Map<String, Object>> aggregate(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String region) {
        Map<String, Object> response = new HashMap<>();
        if (province == null || province.isEmpty()) {
            // 未选择地域时，返回空列表
            response.put("success", true);
            response.put("data", List.of());
            return ResponseEntity.ok(response);
        }
        if (city == null || city.isEmpty()) {
            List<Map<String, Object>> stats = successfulServiceMapper.getAggregateByCity(startDate, endDate, province);
            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } else {
            List<Map<String, Object>> stats = successfulServiceMapper.getAggregateByRegion(startDate, endDate, province, city, region);
            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        }
    }

    // 省级汇总：各省在时间段内的需求发布数与成功响应数
    @GetMapping("/province-summary")
    public ResponseEntity<Map<String, Object>> provinceSummary(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = successfulServiceMapper.getProvinceSummary(startDate, endDate);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }

    // 服务类型汇总：各服务类型在时间段内的需求发布数与成功响应数
    @GetMapping("/service-type-summary")
    public ResponseEntity<Map<String, Object>> serviceTypeSummary(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> stats = successfulServiceMapper.getServiceTypeSummary(startDate, endDate);
        response.put("success", true);
        response.put("data", stats);
        return ResponseEntity.ok(response);
    }
}


