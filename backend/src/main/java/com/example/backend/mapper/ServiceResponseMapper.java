package com.example.backend.mapper;

import com.example.backend.entity.ServiceResponse;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ServiceResponseMapper {
    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "WHERE sr.id = #{id}")
    ServiceResponse findByIdWithDetails(Integer id);

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "WHERE sr.request_id = #{requestId}")
    List<ServiceResponse> findByRequestId(Integer requestId);

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "WHERE sr.user_id = #{userId} " +
            "ORDER BY sr.create_time DESC")
    List<ServiceResponse> findByUserId(Integer userId);

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "WHERE sr.user_id = #{userId} AND sr.status = #{status} " +
            "ORDER BY sr.create_time DESC")
    List<ServiceResponse> findByUserIdAndStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    @Insert("INSERT INTO service_responses (request_id, user_id, description, image_files, video_files, status) " +
            "VALUES (#{requestId}, #{userId}, #{description}, #{imageFiles}, #{videoFiles}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceResponse response);

    @Update("UPDATE service_responses SET description = #{description}, image_files = #{imageFiles}, " +
            "video_files = #{videoFiles}, update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND status = 0")
    int update(ServiceResponse response);

    @Update("UPDATE service_responses SET status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Delete("DELETE FROM service_responses WHERE id = #{id} AND status = 0")
    int delete(Integer id);
}


