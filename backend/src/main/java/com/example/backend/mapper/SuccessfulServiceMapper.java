package com.example.backend.mapper;

import com.example.backend.entity.SuccessfulService;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SuccessfulServiceMapper {
    @Select("SELECT ss.*, sr.title as request_title, u1.real_name as request_real_name, u1.phone as request_phone, " +
            "u2.real_name as response_real_name, u2.phone as response_phone, r.region_name, r.city, r.province " +
            "FROM successful_services ss " +
            "LEFT JOIN service_requests sr ON ss.request_id = sr.id " +
            "LEFT JOIN users u1 ON ss.request_user_id = u1.id " +
            "LEFT JOIN users u2 ON ss.response_user_id = u2.id " +
            "LEFT JOIN service_requests sreq ON ss.request_id = sreq.id " +
            "LEFT JOIN regions r ON sreq.region_id = r.id " +
            "WHERE ss.id = #{id}")
    SuccessfulService findByIdWithDetails(Integer id);

    @Select("SELECT ss.*, sr.title as request_title, u1.real_name as request_real_name, u1.phone as request_phone, " +
            "u2.real_name as response_real_name, u2.phone as response_phone, r.region_name, r.city, r.province " +
            "FROM successful_services ss " +
            "LEFT JOIN service_requests sr ON ss.request_id = sr.id " +
            "LEFT JOIN users u1 ON ss.request_user_id = u1.id " +
            "LEFT JOIN users u2 ON ss.response_user_id = u2.id " +
            "LEFT JOIN service_requests sreq ON ss.request_id = sreq.id " +
            "LEFT JOIN regions r ON sreq.region_id = r.id " +
            "ORDER BY ss.accept_date DESC")
    List<SuccessfulService> findAll();

    @Insert("INSERT INTO successful_services (request_id, request_user_id, response_id, response_user_id, accept_date) " +
            "VALUES (#{requestId}, #{requestUserId}, #{responseId}, #{responseUserId}, #{acceptDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SuccessfulService service);

    @Select("SELECT COUNT(*) as request_count, COALESCE(SUM(ss.id) IS NOT NULL, 0) as success_count " +
            "FROM service_requests sr " +
            "LEFT JOIN successful_services ss ON sr.id = ss.request_id " +
            "WHERE sr.create_time BETWEEN #{startDate} AND #{endDate}")
    List<Object> getMonthlyStats(@Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT r.province, r.city, COUNT(DISTINCT sr.id) as request_count, " +
            "COUNT(DISTINCT ss.id) as success_count " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN successful_services ss ON sr.id = ss.request_id " +
            "WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY r.province, r.city")
    List<Object> getStatsByRegion(@Param("startDate") String startDate, @Param("endDate") String endDate);
}

