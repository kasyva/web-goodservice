package com.example.backend.controller;

import com.example.backend.entity.ServiceType;
import com.example.backend.service.ServiceTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-types")
@CrossOrigin(origins = "*")
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    public ServiceTypeController(ServiceTypeService serviceTypeService) {
        this.serviceTypeService = serviceTypeService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllServiceTypes() {
        Map<String, Object> response = new HashMap<>();
        List<ServiceType> types = serviceTypeService.findAll();
        response.put("success", true);
        response.put("data", types);
        return ResponseEntity.ok(response);
    }
}
