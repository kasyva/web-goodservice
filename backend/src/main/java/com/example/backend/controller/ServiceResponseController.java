package com.example.backend.controller;

import com.example.backend.entity.ServiceResponse;
import com.example.backend.service.ServiceResponseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-responses")
@CrossOrigin(origins = "*")
public class ServiceResponseController {

    private final ServiceResponseService serviceResponseService;

    public ServiceResponseController(ServiceResponseService serviceResponseService) {
        this.serviceResponseService = serviceResponseService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllResponses() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> result = serviceResponseService.findAll();
        response.put("success", true);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/request/{requestId}")
    public ResponseEntity<Map<String, Object>> getResponsesByRequest(@PathVariable Integer requestId) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceResponse> responses = serviceResponseService.findByRequestId(requestId);
        response.put("success", true);
        response.put("data", responses);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getResponsesByUser(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> result = serviceResponseService.findByUserId(userId);
        response.put("success", true);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getResponse(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        ServiceResponse resp = serviceResponseService.findById(id);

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
    public ResponseEntity<Map<String, Object>> createResponse(@RequestBody ServiceResponse serviceResponse) {
        Map<String, Object> result = new HashMap<>();
        serviceResponseService.create(serviceResponse);
        result.put("success", true);
        result.put("message", "提交成功");
        result.put("data", serviceResponse);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateResponse(@PathVariable Integer id,
                                                               @RequestBody ServiceResponse serviceResponse) {
        Map<String, Object> result = new HashMap<>();
        serviceResponse.setId(id);
        int rows = serviceResponseService.update(serviceResponse);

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
    public ResponseEntity<Map<String, Object>> updateResponseStatus(@PathVariable Integer id,
                                                                     @RequestBody Map<String, Integer> statusData) {
        Map<String, Object> result = new HashMap<>();
        Integer status = statusData.get("status");
        int rows = serviceResponseService.updateStatus(id, status);

        if (rows == 0) {
            result.put("success", false);
            result.put("message", "更新失败");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteResponse(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        int rows = serviceResponseService.delete(id);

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
