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
    @Results(id = "ServiceRequestResultMap", value = {
        @Result(column = "id", property = "id"),
        @Result(column = "user_id", property = "userId"),
        @Result(column = "region_id", property = "regionId"),
        @Result(column = "service_type", property = "serviceType"),
        @Result(column = "title", property = "title"),
        @Result(column = "description", property = "description"),
        @Result(column = "required_time", property = "requiredTime"),
        @Result(column = "image_files", property = "imageFiles"),
        @Result(column = "video_files", property = "videoFiles"),
        @Result(column = "status", property = "status"),
        @Result(column = "create_time", property = "createTime"),
        @Result(column = "update_time", property = "updateTime"),
        @Result(column = "region_name", property = "regionName"),
        @Result(column = "city", property = "city"),
        @Result(column = "province", property = "province"),
        @Result(column = "real_name", property = "realName"),
        @Result(column = "phone", property = "phone")
    })
    ServiceRequest findByIdWithDetails(Integer id);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.status = #{status} " +
            "ORDER BY sr.create_time DESC")
    @ResultMap("ServiceRequestResultMap")
    List<ServiceRequest> findByStatus(Integer status);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.user_id = #{userId} " +
            "ORDER BY sr.create_time DESC")
    @ResultMap("ServiceRequestResultMap")
    List<ServiceRequest> findByUserId(Integer userId);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.service_type LIKE '%' || #{serviceType} || '%' " +
            "ORDER BY sr.create_time DESC")
    @ResultMap("ServiceRequestResultMap")
    List<ServiceRequest> findByServiceType(String serviceType);

    @Select("SELECT sr.*, r.region_name, r.city, r.province, u.real_name, u.phone " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "WHERE sr.title LIKE '%' || #{keyword} || '%' " +
            "ORDER BY sr.create_time DESC")
    @ResultMap("ServiceRequestResultMap")
    List<ServiceRequest> searchByKeyword(String keyword);

    @Insert("INSERT INTO service_requests (user_id, region_id, service_type, title, description, required_time, image_files, video_files, status) " +
            "VALUES (#{userId}, #{regionId}, #{serviceType}, #{title}, #{description}, #{requiredTime}, #{imageFiles}, #{videoFiles}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")//自增生成主键，将生成的主键赋给id
    int insert(ServiceRequest request);

    @Update("UPDATE service_requests SET region_id = #{regionId}, service_type = #{serviceType}, " +
            "title = #{title}, description = #{description}, required_time = #{requiredTime}, image_files = #{imageFiles}, " +
            "video_files = #{videoFiles}, update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND status = 0")
    int update(ServiceRequest request);

    @Update("UPDATE service_requests SET status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Delete("DELETE FROM service_requests WHERE id = #{id} AND status = 0")
    int delete(Integer id);
}

