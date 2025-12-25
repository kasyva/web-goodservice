package com.example.backend.entity;

import java.time.LocalDateTime;

/**
 * 服务响应实体
 */
public class ServiceResponse {
    private Integer id;
    private Integer requestId;
    private Integer userId;
    private String description;
    private String imageFiles;
    private String videoFiles;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ========== 对象关联 ==========
    // 响应对应的需求
    private ServiceRequest request;
    // 提交响应的用户
    private User user;

    // ========== 兼容旧代码的平铺字段 ==========
    private String realName;
    private String phone;
    private String username;
    private String title;
    private LocalDateTime requiredTime;
    private String serviceType;
    private String province;
    private String city;
    private String regionName;

    public ServiceResponse() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageFiles() { return imageFiles; }
    public void setImageFiles(String imageFiles) { this.imageFiles = imageFiles; }

    public String getVideoFiles() { return videoFiles; }
    public void setVideoFiles(String videoFiles) { this.videoFiles = videoFiles; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    // 对象关联 getter/setter
    public ServiceRequest getRequest() { return request; }
    public void setRequest(ServiceRequest request) { this.request = request; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // 兼容字段 getter/setter
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDateTime getRequiredTime() { return requiredTime; }
    public void setRequiredTime(LocalDateTime requiredTime) { this.requiredTime = requiredTime; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
}
