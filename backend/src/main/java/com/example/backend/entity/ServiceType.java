package com.example.backend.entity;

/**
 * 服务类型实体
 */
public class ServiceType {
    private Integer id;
    private String typeCode;
    private String typeName;
    private String description;

    public ServiceType() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTypeCode() { return typeCode; }
    public void setTypeCode(String typeCode) { this.typeCode = typeCode; }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
