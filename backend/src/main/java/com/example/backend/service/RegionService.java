package com.example.backend.service;

import com.example.backend.entity.Region;
import com.example.backend.mapper.RegionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegionService {

    private final RegionMapper regionMapper;

    public RegionService(RegionMapper regionMapper) {
        this.regionMapper = regionMapper;
    }

    public List<Region> findAll() {
        return regionMapper.findAll();
    }

    public List<Region> findByProvince(String province) {
        return regionMapper.findByProvince(province);
    }
}
