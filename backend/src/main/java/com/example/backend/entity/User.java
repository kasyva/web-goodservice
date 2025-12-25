package com.example.backend.entity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户实体
 */
public class User {
    private Integer id;
    private String username;
    private String password;
    private String userType;
    private String realName;
    private String phone;
    private String userProfile;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 对象关联：用户发布的需求列表
    private List<ServiceRequest> serviceRequests;
    // 对象关联：用户提交的响应列表
    private List<ServiceResponse> serviceResponses;

    public User() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUserProfile() { return userProfile; }
    public void setUserProfile(String userProfile) { this.userProfile = userProfile; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public List<ServiceRequest> getServiceRequests() { return serviceRequests; }
    public void setServiceRequests(List<ServiceRequest> serviceRequests) { this.serviceRequests = serviceRequests; }

    public List<ServiceResponse> getServiceResponses() { return serviceResponses; }
    public void setServiceResponses(List<ServiceResponse> serviceResponses) { this.serviceResponses = serviceResponses; }
}
