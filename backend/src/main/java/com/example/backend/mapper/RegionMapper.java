package com.example.backend.mapper;

import com.example.backend.entity.Region;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RegionMapper {
    @Select("SELECT * FROM regions")
    List<Region> findAll();

    @Select("SELECT * FROM regions WHERE id = #{id}")
    Region findById(Integer id);

    @Select("SELECT * FROM regions WHERE province = #{province}")
    List<Region> findByProvince(String province);

    @Select("SELECT * FROM regions WHERE city = #{city}")
    List<Region> findByCity(String city);
}


