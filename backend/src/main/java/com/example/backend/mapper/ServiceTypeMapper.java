package com.example.backend.mapper;

import com.example.backend.entity.ServiceType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ServiceTypeMapper {
    @Select("SELECT * FROM service_types")
    List<ServiceType> findAll();

    @Select("SELECT * FROM service_types WHERE id = #{id}")
    ServiceType findById(Integer id);
}


