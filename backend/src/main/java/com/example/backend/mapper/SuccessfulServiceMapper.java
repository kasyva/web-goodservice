package com.example.backend.mapper;

import com.example.backend.entity.SuccessfulService;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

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

    @Select("SELECT COUNT(*) FROM successful_services WHERE request_id = #{requestId} AND response_id = #{responseId}")
    int countByRequestAndResponse(@Param("requestId") Integer requestId, @Param("responseId") Integer responseId);

    @Select("SELECT FORMATDATETIME(sr.create_time, 'yyyy-MM') AS month_str, " +
            "COALESCE(r.region_name, '全部') AS region_name, " +
            "sr.service_type AS service_type, " +
            "COUNT(DISTINCT sr.id) AS request_count, " +
            "COUNT(DISTINCT CASE WHEN resp.status = 1 THEN resp.id END) AS success_count " +
            "FROM service_requests sr " +
            "LEFT JOIN service_responses resp ON sr.id = resp.request_id " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "AND (#{regionId} IS NULL OR sr.region_id = #{regionId}) " +
            "GROUP BY FORMATDATETIME(sr.create_time, 'yyyy-MM'), r.region_name, sr.service_type " +
            "ORDER BY 1")
    List<Map<String, Object>> getMonthlyStats(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate,
                                              @Param("regionId") Integer regionId);

    @Select("SELECT r.province, r.city, COUNT(DISTINCT sr.id) as request_count, " +
            "COUNT(DISTINCT CASE WHEN resp.status = 1 THEN resp.id END) as success_count " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN service_responses resp ON sr.id = resp.request_id " +
            "WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY r.province, r.city")
    List<Object> getStatsByRegion(@Param("startDate") String startDate, @Param("endDate") String endDate);
}

