package com.example.backend.controller;

import com.example.backend.entity.ServiceType;
import com.example.backend.mapper.ServiceTypeMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-types")
@CrossOrigin(origins = "*")
public class ServiceTypeController {

    private final ServiceTypeMapper serviceTypeMapper;

    public ServiceTypeController(ServiceTypeMapper serviceTypeMapper) {
        this.serviceTypeMapper = serviceTypeMapper;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllServiceTypes() {
        Map<String, Object> response = new HashMap<>();
        List<ServiceType> types = serviceTypeMapper.findAll();
        response.put("success", true);
        response.put("data", types);
        return ResponseEntity.ok(response);
    }
}


