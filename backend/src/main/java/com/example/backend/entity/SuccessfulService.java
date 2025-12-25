package com.example.backend.entity;

import java.time.LocalDate;

/**
 * 成功服务记录实体
 */
public class SuccessfulService {
    private Integer id;
    private Integer requestId;
    private Integer requestUserId;
    private Integer responseId;
    private Integer responseUserId;
    private LocalDate acceptDate;

    // ========== 对象关联 ==========
    // 关联的服务需求
    private ServiceRequest request;
    // 需求发布者
    private User requestUser;
    // 关联的服务响应
    private ServiceResponse response;
    // 响应提交者
    private User responseUser;

    // ========== 兼容旧代码的平铺字段 ==========
    private String requestTitle;
    private String requestRealName;
    private String requestPhone;
    private String responseRealName;
    private String responsePhone;
    private String regionName;
    private String city;
    private String province;

    public SuccessfulService() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }

    public Integer getRequestUserId() { return requestUserId; }
    public void setRequestUserId(Integer requestUserId) { this.requestUserId = requestUserId; }

    public Integer getResponseId() { return responseId; }
    public void setResponseId(Integer responseId) { this.responseId = responseId; }

    public Integer getResponseUserId() { return responseUserId; }
    public void setResponseUserId(Integer responseUserId) { this.responseUserId = responseUserId; }

    public LocalDate getAcceptDate() { return acceptDate; }
    public void setAcceptDate(LocalDate acceptDate) { this.acceptDate = acceptDate; }

    // 对象关联 getter/setter
    public ServiceRequest getRequest() { return request; }
    public void setRequest(ServiceRequest request) { this.request = request; }

    public User getRequestUser() { return requestUser; }
    public void setRequestUser(User requestUser) { this.requestUser = requestUser; }

    public ServiceResponse getResponse() { return response; }
    public void setResponse(ServiceResponse response) { this.response = response; }

    public User getResponseUser() { return responseUser; }
    public void setResponseUser(User responseUser) { this.responseUser = responseUser; }

    // 兼容字段 getter/setter
    public String getRequestTitle() { return requestTitle; }
    public void setRequestTitle(String requestTitle) { this.requestTitle = requestTitle; }

    public String getRequestRealName() { return requestRealName; }
    public void setRequestRealName(String requestRealName) { this.requestRealName = requestRealName; }

    public String getRequestPhone() { return requestPhone; }
    public void setRequestPhone(String requestPhone) { this.requestPhone = requestPhone; }

    public String getResponseRealName() { return responseRealName; }
    public void setResponseRealName(String responseRealName) { this.responseRealName = responseRealName; }

    public String getResponsePhone() { return responsePhone; }
    public void setResponsePhone(String responsePhone) { this.responsePhone = responsePhone; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
}
