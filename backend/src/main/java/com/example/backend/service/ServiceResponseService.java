package com.example.backend.service;

import com.example.backend.entity.Region;
import com.example.backend.entity.ServiceRequest;
import com.example.backend.entity.ServiceResponse;
import com.example.backend.entity.SuccessfulService;
import com.example.backend.mapper.RegionMapper;
import com.example.backend.mapper.ServiceRequestMapper;
import com.example.backend.mapper.ServiceResponseMapper;
import com.example.backend.mapper.SuccessfulServiceMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ServiceResponseService {

    private final ServiceResponseMapper serviceResponseMapper;
    private final ServiceRequestMapper serviceRequestMapper;
    private final RegionMapper regionMapper;
    private final SuccessfulServiceMapper successfulServiceMapper;

    public ServiceResponseService(ServiceResponseMapper serviceResponseMapper,
                                   ServiceRequestMapper serviceRequestMapper,
                                   RegionMapper regionMapper,
                                   SuccessfulServiceMapper successfulServiceMapper) {
        this.serviceResponseMapper = serviceResponseMapper;
        this.serviceRequestMapper = serviceRequestMapper;
        this.regionMapper = regionMapper;
        this.successfulServiceMapper = successfulServiceMapper;
    }

    public List<Map<String, Object>> findAll() {
        List<ServiceResponse> respList = serviceResponseMapper.findAll();
        return buildResponseList(respList);
    }

    public List<ServiceResponse> findByRequestId(Integer requestId) {
        return serviceResponseMapper.findByRequestId(requestId);
    }

    public List<Map<String, Object>> findByUserId(Integer userId) {
        List<ServiceResponse> respList = serviceResponseMapper.findByUserId(userId);
        return buildResponseList(respList);
    }

    public ServiceResponse findById(Integer id) {
        return serviceResponseMapper.findByIdWithDetails(id);
    }

    public void create(ServiceResponse response) {
        response.setStatus(0);
        serviceResponseMapper.insert(response);
    }

    public int update(ServiceResponse response) {
        return serviceResponseMapper.update(response);
    }

    public int updateStatus(Integer id, Integer status) {
        int rows = serviceResponseMapper.updateStatus(id, status);
        if (rows > 0 && status != null && status == 1) {
            recordSuccessfulService(id);
        }
        return rows;
    }

    public int delete(Integer id) {
        return serviceResponseMapper.delete(id);
    }

    private void recordSuccessfulService(Integer responseId) {
        ServiceResponse sr = serviceResponseMapper.findByIdWithDetails(responseId);
        if (sr == null) return;

        Integer requestId = sr.getRequestId();
        Integer responseUserId = sr.getUserId();

        ServiceRequest req = serviceRequestMapper.findByIdWithDetails(requestId);
        if (req == null) return;

        Integer requestUserId = req.getUserId();

        int exist = successfulServiceMapper.countByRequestAndResponse(requestId, responseId);
        if (exist == 0) {
            SuccessfulService ss = new SuccessfulService();
            ss.setRequestId(requestId);
            ss.setRequestUserId(requestUserId);
            ss.setResponseId(responseId);
            ss.setResponseUserId(responseUserId);
            ss.setAcceptDate(LocalDate.now());
            successfulServiceMapper.insert(ss);
        }
    }

    private List<Map<String, Object>> buildResponseList(List<ServiceResponse> respList) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (ServiceResponse sr : respList) {
            ServiceRequest req = serviceRequestMapper.findByIdWithDetails(sr.getRequestId());
            if (req == null) continue;

            Region region = regionMapper.findById(req.getRegionId());

            Map<String, Object> item = new HashMap<>();
            item.put("id", sr.getId());
            item.put("requestId", sr.getRequestId());
            item.put("userId", sr.getUserId());
            item.put("description", sr.getDescription());
            item.put("imageFiles", sr.getImageFiles());
            item.put("videoFiles", sr.getVideoFiles());
            item.put("status", sr.getStatus());
            item.put("createTime", sr.getCreateTime());
            item.put("updateTime", sr.getUpdateTime());
            item.put("realName", sr.getRealName());
            item.put("username", sr.getUsername());
            item.put("phone", sr.getPhone());
            item.put("title", sr.getTitle());
            item.put("serviceType", req.getServiceType());

            if (region != null) {
                item.put("province", region.getProvince());
                item.put("city", region.getCity());
                item.put("regionName", region.getRegionName());
            } else {
                item.put("province", null);
                item.put("city", null);
                item.put("regionName", null);
            }

            result.add(item);
        }

        return result;
    }
}
