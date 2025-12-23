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

    @Select("SELECT month_str, province, city, region_name, service_type, " +
            "SUM(request_count) AS request_count, " +
            "SUM(success_count) AS success_count " +
            "FROM ( " +
            "  SELECT FORMATDATETIME(sr.create_time, 'yyyy-MM') AS month_str, " +
            "         r.province AS province, " +
            "         r.city AS city, " +
            "         r.region_name AS region_name, " +
            "         sr.service_type AS service_type, " +
            "         COUNT(DISTINCT sr.id) AS request_count, " +
            "         0 AS success_count " +
            "  FROM service_requests sr " +
            "  LEFT JOIN regions r ON sr.region_id = r.id " +
            "  WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "    AND ( (#{regionId} IS NOT NULL AND sr.region_id = #{regionId}) " +
            "          OR (#{regionId} IS NULL AND (#{province} IS NULL OR r.province = #{province}) " +
            "              AND (#{city} IS NULL OR r.city = #{city}) " +
            "              AND (#{region} IS NULL OR r.region_name = #{region})) ) " +
            "  GROUP BY FORMATDATETIME(sr.create_time, 'yyyy-MM'), r.province, r.city, r.region_name, sr.service_type " +
            "  UNION ALL " +
            "  SELECT FORMATDATETIME(ss.accept_date, 'yyyy-MM') AS month_str, " +
            "         r.province AS province, " +
            "         r.city AS city, " +
            "         r.region_name AS region_name, " +
            "         sr.service_type AS service_type, " +
            "         0 AS request_count, " +
            "         COUNT(*) AS success_count " +
            "  FROM successful_services ss " +
            "  JOIN service_requests sr ON ss.request_id = sr.id " +
            "  LEFT JOIN regions r ON sr.region_id = r.id " +
            "  WHERE ss.accept_date BETWEEN #{startDate} AND #{endDate} " +
            "    AND ( (#{regionId} IS NOT NULL AND sr.region_id = #{regionId}) " +
            "          OR (#{regionId} IS NULL AND (#{province} IS NULL OR r.province = #{province}) " +
            "              AND (#{city} IS NULL OR r.city = #{city}) " +
            "              AND (#{region} IS NULL OR r.region_name = #{region})) ) " +
            "  GROUP BY FORMATDATETIME(ss.accept_date, 'yyyy-MM'), r.province, r.city, r.region_name, sr.service_type " +
            ") t " +
            "GROUP BY month_str, province, city, region_name, service_type " +
            "ORDER BY month_str")
    List<Map<String, Object>> getMonthlyStats(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate,
                                              @Param("regionId") Integer regionId,
                                              @Param("province") String province,
                                              @Param("city") String city,
                                              @Param("region") String region);

    @Select("SELECT r.province, r.city, COUNT(DISTINCT sr.id) as request_count, " +
            "COUNT(DISTINCT CASE WHEN resp.status = 1 THEN resp.id END) as success_count " +
            "FROM service_requests sr " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "LEFT JOIN service_responses resp ON sr.id = resp.request_id " +
            "WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY r.province, r.city")
    List<Object> getStatsByRegion(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // 省级：按市 + 服务类型聚合，补零
    @Select("SELECT c.province, c.city, st.service_type, " +
            "COALESCE(req.request_count, 0) AS request_count, " +
            "COALESCE(succ.success_count, 0) AS success_count " +
            "FROM (SELECT DISTINCT province, city FROM regions WHERE province = #{province} AND city IS NOT NULL) c " +
            "CROSS JOIN (SELECT type_name AS service_type FROM service_types) st " +
            "LEFT JOIN ( " +
            "  SELECT r.city, sr.service_type, COUNT(DISTINCT sr.id) AS request_count " +
            "  FROM service_requests sr " +
            "  JOIN regions r ON sr.region_id = r.id " +
            "  WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "    AND r.province = #{province} " +
            "  GROUP BY r.city, sr.service_type " +
            ") req ON req.city = c.city AND req.service_type = st.service_type " +
            "LEFT JOIN ( " +
            "  SELECT r.city, sr.service_type, COUNT(*) AS success_count " +
            "  FROM successful_services ss " +
            "  JOIN service_requests sr ON ss.request_id = sr.id " +
            "  JOIN regions r ON sr.region_id = r.id " +
            "  WHERE ss.accept_date BETWEEN #{startDate} AND #{endDate} " +
            "    AND r.province = #{province} " +
            "  GROUP BY r.city, sr.service_type " +
            ") succ ON succ.city = c.city AND succ.service_type = st.service_type " +
            "ORDER BY c.city, st.service_type")
    List<Map<String, Object>> getAggregateByCity(@Param("startDate") String startDate,
                                                 @Param("endDate") String endDate,
                                                 @Param("province") String province);

    // 市级：按区 + 服务类型聚合，补零；可选按具体区过滤
    @Select("SELECT c.province, c.city, c.region_name, st.service_type, " +
            "COALESCE(req.request_count, 0) AS request_count, " +
            "COALESCE(succ.success_count, 0) AS success_count " +
            "FROM (SELECT DISTINCT province, city, region_name FROM regions WHERE province = #{province} AND city = #{city} " +
            "      AND region_name IS NOT NULL " +
            "      AND (#{region} IS NULL OR region_name = #{region})) c " +
            "CROSS JOIN (SELECT type_name AS service_type FROM service_types) st " +
            "LEFT JOIN ( " +
            "  SELECT r.region_name, sr.service_type, COUNT(DISTINCT sr.id) AS request_count " +
            "  FROM service_requests sr " +
            "  JOIN regions r ON sr.region_id = r.id " +
            "  WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} " +
            "    AND r.province = #{province} AND r.city = #{city} " +
            "    AND (#{region} IS NULL OR r.region_name = #{region}) " +
            "  GROUP BY r.region_name, sr.service_type " +
            ") req ON req.region_name = c.region_name AND req.service_type = st.service_type " +
            "LEFT JOIN ( " +
            "  SELECT r.region_name, sr.service_type, COUNT(*) AS success_count " +
            "  FROM successful_services ss " +
            "  JOIN service_requests sr ON ss.request_id = sr.id " +
            "  JOIN regions r ON sr.region_id = r.id " +
            "  WHERE ss.accept_date BETWEEN #{startDate} AND #{endDate} " +
            "    AND r.province = #{province} AND r.city = #{city} " +
            "    AND (#{region} IS NULL OR r.region_name = #{region}) " +
            "  GROUP BY r.region_name, sr.service_type " +
            ") succ ON succ.region_name = c.region_name AND succ.service_type = st.service_type " +
            "ORDER BY c.region_name, st.service_type")
    List<Map<String, Object>> getAggregateByRegion(@Param("startDate") String startDate,
                                                   @Param("endDate") String endDate,
                                                   @Param("province") String province,
                                                   @Param("city") String city,
                                                   @Param("region") String region);
    @Select("SELECT t.province AS province, SUM(t.request_count) AS request_count, SUM(t.success_count) AS success_count \n" +
            "FROM ( \n" +
            "  SELECT r.province AS province, COUNT(DISTINCT sr.id) AS request_count, 0 AS success_count \n" +
            "  FROM service_requests sr \n" +
            "  JOIN regions r ON sr.region_id = r.id \n" +
            "  WHERE sr.create_time BETWEEN #{startDate} AND #{endDate} \n" +
            "  GROUP BY r.province \n" +
            "  UNION ALL \n" +
            "  SELECT r.province AS province, 0 AS request_count, COUNT(*) AS success_count \n" +
            "  FROM successful_services ss \n" +
            "  JOIN service_requests sr ON ss.request_id = sr.id \n" +
            "  JOIN regions r ON sr.region_id = r.id \n" +
            "  WHERE ss.accept_date BETWEEN #{startDate} AND #{endDate} \n" +
            "  GROUP BY r.province \n" +
            ") t \n" +
            "GROUP BY t.province \n" +
            "ORDER BY t.province")
    List<Map<String, Object>> getProvinceSummary(@Param("startDate") String startDate,
                                                 @Param("endDate") String endDate);


    @Select("SELECT st.service_type, COALESCE(req.cnt, 0) AS request_count, COALESCE(succ.cnt, 0) AS success_count " +
        "FROM (SELECT DISTINCT type_name AS service_type FROM service_types) st " +
        "LEFT JOIN (SELECT service_type, COUNT(*) AS cnt FROM service_requests WHERE create_time BETWEEN #{startDate} AND #{endDate} GROUP BY service_type) req ON st.service_type = req.service_type " +
        "LEFT JOIN (SELECT sr.service_type, COUNT(*) AS cnt FROM successful_services ss JOIN service_requests sr ON ss.request_id = sr.id WHERE ss.accept_date BETWEEN #{startDate} AND #{endDate} GROUP BY sr.service_type) succ ON st.service_type = succ.service_type")
    List<Map<String, Object>> getServiceTypeSummary(@Param("startDate") String startDate, @Param("endDate") String endDate);

}
