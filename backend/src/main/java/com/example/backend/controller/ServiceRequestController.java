package com.example.backend.controller;

import com.example.backend.entity.ServiceRequest;
import com.example.backend.service.ServiceRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-requests")
@CrossOrigin(origins = "*")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    public ServiceRequestController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }
    //创建需求
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRequest(@RequestBody ServiceRequest request) {
        Map<String, Object> response = new HashMap<>();
        //调用service创建需求
        serviceRequestService.create(request);

        response.put("success", true);
        response.put("message", "发布成功");
        response.put("data", request);
        return ResponseEntity.ok(response);
    }
    //获取所有需求
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRequests(@RequestParam(required = false) String serviceType) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceRequest> requests = serviceRequestService.findAll(serviceType);
        response.put("success", true);
        response.put("data", requests);
        return ResponseEntity.ok(response);
    }
    //获取单个需求详情
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRequest(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        ServiceRequest request = serviceRequestService.findById(id);

        if (request == null) {
            response.put("success", false);
            response.put("message", "需求不存在");
            return ResponseEntity.ok(response);
        }

        response.put("success", true);
        response.put("data", request);
        return ResponseEntity.ok(response);
    }
    //获取用户所有需求
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getRequestsByUser(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        List<ServiceRequest> requests = serviceRequestService.findByUserId(userId);
        response.put("success", true);
        response.put("data", requests);
        return ResponseEntity.ok(response);
    }
    //更新需求
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRequest(@PathVariable Integer id,
                                                              @RequestBody ServiceRequest request) {
        Map<String, Object> response = new HashMap<>();
        //将路径参数重的id设置到请求对象中
        request.setId(id);
        int rows = serviceRequestService.update(request);
        //根据影响的行数判断结果
        if (rows == 0) {
            response.put("success", false);
            response.put("message", "更新失败：需求不存在或已被响应");
        } else {
            response.put("success", true);
            response.put("message", "更新成功");
        }

        return ResponseEntity.ok(response);
    }
    //删除需求
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRequest(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        int rows = serviceRequestService.delete(id);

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
