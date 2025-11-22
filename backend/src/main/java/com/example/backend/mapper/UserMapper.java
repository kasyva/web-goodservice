package com.example.backend.mapper;

import com.example.backend.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Integer id);

    @Insert("INSERT INTO users (username, password, user_type, real_name, phone, user_profile) " +
            "VALUES (#{username}, #{password}, #{userType}, #{realName}, #{phone}, #{userProfile})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE users SET real_name = #{realName}, phone = #{phone}, user_profile = #{userProfile}, password = #{password}, " +
            "update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int update(User user);

    @Select("SELECT * FROM users WHERE user_type = #{userType} ORDER BY id")
    List<User> findByType(String userType);

    @Select("SELECT COUNT(*) FROM users WHERE user_type = #{userType}")
    int countByType(String userType);
}
