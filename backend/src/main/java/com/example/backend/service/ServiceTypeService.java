package com.example.backend.service;

import com.example.backend.entity.ServiceType;
import com.example.backend.mapper.ServiceTypeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceTypeService {

    private final ServiceTypeMapper serviceTypeMapper;

    public ServiceTypeService(ServiceTypeMapper serviceTypeMapper) {
        this.serviceTypeMapper = serviceTypeMapper;
    }

    public List<ServiceType> findAll() {
        return serviceTypeMapper.findAll();
    }
}
