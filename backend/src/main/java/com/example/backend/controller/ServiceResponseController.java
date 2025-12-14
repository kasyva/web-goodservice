package com.example.backend.controller;

import com.example.backend.entity.ServiceResponse;
import com.example.backend.entity.ServiceRequest;
import com.example.backend.entity.Region;
import com.example.backend.mapper.ServiceResponseMapper;
import com.example.backend.mapper.ServiceRequestMapper;
import com.example.backend.mapper.RegionMapper;
import com.example.backend.mapper.SuccessfulServiceMapper;
import com.example.backend.entity.SuccessfulService;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-responses")
@CrossOrigin(origins = "*")
public class ServiceResponseController {

    private final ServiceResponseMapper serviceResponseMapper;
    private final ServiceRequestMapper serviceRequestMapper;
    private final RegionMapper regionMapper;
    private final SuccessfulServiceMapper successfulServiceMapper;

    public ServiceResponseController(
            ServiceResponseMapper serviceResponseMapper,
            ServiceRequestMapper serviceRequestMapper,
            RegionMapper regionMapper,
            SuccessfulServiceMapper successfulServiceMapper
    ) {
        this.serviceResponseMapper = serviceResponseMapper;
        this.serviceRequestMapper = serviceRequestMapper;
        this.regionMapper = regionMapper;
        this.successfulServiceMapper = successfulServiceMapper;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllResponses() {
        Map<String, Object> response = new HashMap<>();
        List<ServiceResponse> respList = serviceResponseMapper.findAll();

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

            // 用户信息
            item.put("realName", sr.getRealName());
            item.put("username", sr.getUsername());
            item.put("phone", sr.getPhone());
            item.put("title", sr.getTitle());

            // 服务类型
            item.put("serviceType", req.getServiceType());

            // 地域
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

        response.put("success", true);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/request/{requestId}")
    public ResponseEntity<Map<String, Object>> getResponsesByRequest(@PathVariable Integer requestId) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceResponse> responses = serviceResponseMapper.findByRequestId(requestId);
        response.put("success", true);
        response.put("data", responses);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getResponsesByUser(@PathVariable Integer userId) {

        Map<String, Object> response = new HashMap<>();
        List<ServiceResponse> respList = serviceResponseMapper.findByUserId(userId);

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

            // 用户信息
            item.put("realName", sr.getRealName());
            item.put("username", sr.getUsername());
            item.put("phone", sr.getPhone());
            item.put("title", sr.getTitle());

            // 服务类型
            item.put("serviceType", req.getServiceType());

            // 地域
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

        response.put("success", true);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getResponse(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        ServiceResponse resp = serviceResponseMapper.findByIdWithDetails(id);

        if (resp == null) {
            response.put("success", false);
            response.put("message", "响应不存在");
            return ResponseEntity.ok(response);
        }

        response.put("success", true);
        response.put("data", resp);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createResponse(@RequestBody ServiceResponse response) {
        Map<String, Object> result = new HashMap<>();
        
        response.setStatus(0);
        serviceResponseMapper.insert(response);
        
        result.put("success", true);
        result.put("message", "提交成功");
        result.put("data", response);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateResponse(@PathVariable Integer id, @RequestBody ServiceResponse response) {
        Map<String, Object> result = new HashMap<>();
        
        response.setId(id);
        int rows = serviceResponseMapper.update(response);
        
        if (rows == 0) {
            result.put("success", false);
            result.put("message", "更新失败：响应不存在或已被接受");
        } else {
            result.put("success", true);
            result.put("message", "更新成功");
        }
        
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateResponseStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> statusData) {
        Map<String, Object> result = new HashMap<>();

        Integer status = statusData.get("status");
        int rows = serviceResponseMapper.updateStatus(id, status);

        if (rows == 0) {
            result.put("success", false);
            result.put("message", "更新失败");
            return ResponseEntity.ok(result);
        }

        // 当响应被同意（status == 1）时，写入成功明细表（去重）
        if (status != null && status == 1) {
            ServiceResponse sr = serviceResponseMapper.findByIdWithDetails(id);
            if (sr != null) {
                Integer requestId = sr.getRequestId();
                Integer responseUserId = sr.getUserId();

                ServiceRequest req = serviceRequestMapper.findByIdWithDetails(requestId);
                if (req != null) {
                    Integer requestUserId = req.getUserId();

                    int exist = successfulServiceMapper.countByRequestAndResponse(requestId, id);
                    if (exist == 0) {
                        SuccessfulService ss = new SuccessfulService();
                        ss.setRequestId(requestId);
                        ss.setRequestUserId(requestUserId);
                        ss.setResponseId(id);
                        ss.setResponseUserId(responseUserId);
                        ss.setAcceptDate(LocalDate.now());
                        successfulServiceMapper.insert(ss);
                    }
                }
            }
        }

        result.put("success", true);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteResponse(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        
        int rows = serviceResponseMapper.delete(id);
        
        if (rows == 0) {
            result.put("success", false);
            result.put("message", "删除失败：响应不存在或已被接受");
        } else {
            result.put("success", true);
            result.put("message", "删除成功");
        }
        
        return ResponseEntity.ok(result);
    }
}


