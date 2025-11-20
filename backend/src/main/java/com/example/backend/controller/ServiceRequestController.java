package com.example.backend.controller;

import com.example.backend.entity.ServiceRequest;
import com.example.backend.mapper.ServiceRequestMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-requests")
@CrossOrigin(origins = "*")
public class ServiceRequestController {

    private final ServiceRequestMapper serviceRequestMapper;

    public ServiceRequestController(ServiceRequestMapper serviceRequestMapper) {
        this.serviceRequestMapper = serviceRequestMapper;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRequests(@RequestParam(required = false) String serviceType) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceRequest> requests;

        if (serviceType != null && !serviceType.isEmpty()) {
            requests = serviceRequestMapper.findByServiceType(serviceType);
        } else {
            requests = serviceRequestMapper.findByStatus(0);
        }

        response.put("success", true);
        response.put("data", requests);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRequest(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        ServiceRequest request = serviceRequestMapper.findByIdWithDetails(id);

        if (request == null) {
            response.put("success", false);
            response.put("message", "需求不存在");
            return ResponseEntity.ok(response);
        }

        response.put("success", true);
        response.put("data", request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getRequestsByUser(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceRequest> requests = serviceRequestMapper.findByUserId(userId);
        response.put("success", true);
        response.put("data", requests);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRequest(@RequestBody ServiceRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        request.setStatus(0);
        serviceRequestMapper.insert(request);
        
        response.put("success", true);
        response.put("message", "发布成功");
        response.put("data", request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRequest(@PathVariable Integer id, @RequestBody ServiceRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        request.setId(id);
        int rows = serviceRequestMapper.update(request);
        
        if (rows == 0) {
            response.put("success", false);
            response.put("message", "更新失败：需求不存在或已被响应");
        } else {
            response.put("success", true);
            response.put("message", "更新成功");
        }
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRequest(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        
        int rows = serviceRequestMapper.delete(id);
        
        if (rows == 0) {
            response.put("success", false);
            response.put("message", "删除失败：需求不存在或已被响应");
        } else {
            response.put("success", true);
            response.put("message", "删除成功");
        }
        
        return ResponseEntity.ok(response);
    }
}


