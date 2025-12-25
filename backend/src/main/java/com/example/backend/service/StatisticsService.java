package com.example.backend.service;

import com.example.backend.entity.SuccessfulService;
import com.example.backend.mapper.SuccessfulServiceMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    private final SuccessfulServiceMapper successfulServiceMapper;

    public StatisticsService(SuccessfulServiceMapper successfulServiceMapper) {
        this.successfulServiceMapper = successfulServiceMapper;
    }

    public List<SuccessfulService> findAllSuccessfulServices() {
        return successfulServiceMapper.findAll();
    }

    public List<Map<String, Object>> getMonthlyStats(String startDate, String endDate,
                                                      Integer regionId, String province,
                                                      String city, String region) {
        return successfulServiceMapper.getMonthlyStats(startDate, endDate, regionId, province, city, region);
    }

    public List<Object> getStatsByRegion(String startDate, String endDate) {
        return successfulServiceMapper.getStatsByRegion(startDate, endDate);
    }

    public List<Map<String, Object>> getAggregateByCity(String startDate, String endDate, String province) {
        return successfulServiceMapper.getAggregateByCity(startDate, endDate, province);
    }

    public List<Map<String, Object>> getAggregateByRegion(String startDate, String endDate,
                                                           String province, String city, String region) {
        return successfulServiceMapper.getAggregateByRegion(startDate, endDate, province, city, region);
    }

    public List<Map<String, Object>> getProvinceSummary(String startDate, String endDate) {
        return successfulServiceMapper.getProvinceSummary(startDate, endDate);
    }

    public List<Map<String, Object>> getServiceTypeSummary(String startDate, String endDate) {
        return successfulServiceMapper.getServiceTypeSummary(startDate, endDate);
    }
}
