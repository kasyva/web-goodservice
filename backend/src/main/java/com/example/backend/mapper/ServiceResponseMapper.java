package com.example.backend.mapper;

import com.example.backend.entity.ServiceResponse;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ServiceResponseMapper {
    @Select("SELECT sr.id, sr.request_id, sr.user_id, sr.description, sr.image_files, sr.video_files, sr.status, sr.create_time, sr.update_time, u.real_name, u.phone, u.username, req.title, req.required_time " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "WHERE sr.id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "requestId", column = "request_id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "description", column = "description"),
            @Result(property = "imageFiles", column = "image_files"),
            @Result(property = "videoFiles", column = "video_files"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "realName", column = "real_name"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "username", column = "username"),
            @Result(property = "title", column = "title"),
            @Result(property = "requiredTime", column = "required_time")
    })
    ServiceResponse findByIdWithDetails(Integer id);

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title, req.required_time, req.service_type, " +
            "r.province, r.city, r.region_name " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "LEFT JOIN regions r ON req.region_id = r.id " +
            "ORDER BY sr.create_time DESC")
    List<ServiceResponse> findAll();

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title, req.required_time " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "WHERE sr.request_id = #{requestId}")
    List<ServiceResponse> findByRequestId(Integer requestId);

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title, req.required_time, req.service_type, " +
            "r.province, r.city, r.region_name " +
            "FROM service_responses sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN service_requests req ON sr.request_id = req.id " +
            "LEFT JOIN regions r ON req.region_id = r.id " +
            "WHERE sr.user_id = #{userId} " +
            "ORDER BY sr.create_time DESC")
    List<ServiceResponse> findByUserId(Integer userId);

    @Select("SELECT sr.*, u.real_name, u.phone, u.username, req.title, req.required_time " +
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


