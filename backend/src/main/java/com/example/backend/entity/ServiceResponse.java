package com.example.backend.entity;

import java.time.LocalDateTime;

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

    // 关联信息
    private String realName;
    private String phone;
    private String username;
    private String title;
    private LocalDateTime requiredTime;  // 关联需求的需求时间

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
}


