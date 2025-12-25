package com.example.backend.entity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务需求实体
 */
public class ServiceRequest {
    private Integer id;
    private Integer userId;
    private Integer regionId;
    private String serviceType;
    private String title;
    private String description;
    private LocalDateTime requiredTime;
    private String imageFiles;
    private String videoFiles;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 计算字段：当前状态描述
    private String currentStatus;

    // ========== 对象关联 ==========
    // 发布需求的用户
    private User user;
    // 需求所属地区
    private Region region;
    // 该需求收到的响应列表
    private List<ServiceResponse> responses;

    // ========== 兼容旧代码的平铺字段（从关联对象获取） ==========
    private String regionName;
    private String city;
    private String province;
    private String realName;
    private String phone;

    public ServiceRequest() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getRegionId() { return regionId; }
    public void setRegionId(Integer regionId) { this.regionId = regionId; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getRequiredTime() { return requiredTime; }
    public void setRequiredTime(LocalDateTime requiredTime) { this.requiredTime = requiredTime; }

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

    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }

    // 对象关联 getter/setter
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Region getRegion() { return region; }
    public void setRegion(Region region) { this.region = region; }

    public List<ServiceResponse> getResponses() { return responses; }
    public void setResponses(List<ServiceResponse> responses) { this.responses = responses; }

    // 兼容字段 getter/setter
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
