package com.example.backend.mapper;

import com.example.backend.entity.ServiceRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ServiceRequestMapper {
    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.id = #{id}")
    ServiceRequest findByIdWithDetails(Integer id);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.status = #{status} " +
            "ORDER BY sr.create_time DESC")
    List<ServiceRequest> findByStatus(Integer status);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.user_id = #{userId} " +
            "ORDER BY sr.create_time DESC")
    List<ServiceRequest> findByUserId(Integer userId);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.service_type LIKE '%' || #{serviceType} || '%' " +
            "ORDER BY sr.create_time DESC")
    List<ServiceRequest> findByServiceType(String serviceType);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.title LIKE '%' || #{keyword} || '%' " +
            "ORDER BY sr.create_time DESC")
    List<ServiceRequest> searchByKeyword(String keyword);

    @Insert("INSERT INTO service_requests (user_id, region_id, service_type, title, description, image_files, video_files, status) " +
            "VALUES (#{userId}, #{regionId}, #{serviceType}, #{title}, #{description}, #{imageFiles}, #{videoFiles}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceRequest request);

    @Update("UPDATE service_requests SET region_id = #{regionId}, service_type = #{serviceType}, " +
            "title = #{title}, description = #{description}, image_files = #{imageFiles}, " +
            "video_files = #{videoFiles}, update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND status = 0")
    int update(ServiceRequest request);

    @Update("UPDATE service_requests SET status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Delete("DELETE FROM service_requests WHERE id = #{id} AND status = 0")
    int delete(Integer id);
}

