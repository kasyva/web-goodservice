package com.example.backend.entity;

import java.time.LocalDate;

public class SuccessfulService {
    private Integer id;
    private Integer requestId;
    private Integer requestUserId;
    private Integer responseId;
    private Integer responseUserId;
    private LocalDate acceptDate;

    // 关联信息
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


