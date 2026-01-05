package com.example.backend.service;

import com.example.backend.entity.ServiceRequest;
import com.example.backend.entity.ServiceResponse;
import com.example.backend.mapper.ServiceRequestMapper;
import com.example.backend.mapper.ServiceResponseMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceRequestService {

    private final ServiceRequestMapper serviceRequestMapper;
    private final ServiceResponseMapper serviceResponseMapper;

    public ServiceRequestService(ServiceRequestMapper serviceRequestMapper,
                                  ServiceResponseMapper serviceResponseMapper) {
        this.serviceRequestMapper = serviceRequestMapper;
        this.serviceResponseMapper = serviceResponseMapper;
    }

    public List<ServiceRequest> findAll(String serviceType) {
        //根据参数决定查询方式
        List<ServiceRequest> requests;
        if (serviceType != null && !serviceType.isEmpty()) {
            //按照服务类型查询
            requests = serviceRequestMapper.findByServiceType(serviceType);
        } else {
            //查询所有已发布需求
            requests = serviceRequestMapper.findByStatus(0);
        }
        //计算每个需求当前状态
        calculateStatus(requests);
        return requests;
    }

    public ServiceRequest findById(Integer id) {
        return serviceRequestMapper.findByIdWithDetails(id);
    }

    public List<ServiceRequest> findByUserId(Integer userId) {
        List<ServiceRequest> requests = serviceRequestMapper.findByUserId(userId);
        for (ServiceRequest req : requests) {
            List<ServiceResponse> responses = serviceResponseMapper.findByRequestId(req.getId());
            if (responses == null || responses.isEmpty()) {
                req.setCurrentStatus("已发布");
            } else if (responses.stream().anyMatch(r -> r.getStatus() == 1)) {
                req.setCurrentStatus("已同意");
            } else {
                req.setCurrentStatus("待确认");
            }
        }
        return requests;
    }

    public void create(ServiceRequest request) {
        request.setStatus(0);
        serviceRequestMapper.insert(request);
    }

    public int update(ServiceRequest request) {
        return serviceRequestMapper.update(request);
    }

    public int delete(Integer id) {
        return serviceRequestMapper.delete(id);
    }

    private void calculateStatus(List<ServiceRequest> requests) {
        for (ServiceRequest req : requests) {
            List<ServiceResponse> responses = serviceResponseMapper.findByRequestId(req.getId());
            if (responses.stream().anyMatch(r -> r.getStatus() == 1)) {
                //有响应且被接受
                req.setCurrentStatus("已接受");
            } else {
                req.setCurrentStatus("待服务");
            }
        }
    }
}
