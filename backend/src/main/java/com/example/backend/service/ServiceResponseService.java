package com.example.backend.service;

import com.example.backend.entity.ServiceRequest;
import com.example.backend.entity.ServiceResponse;
import com.example.backend.entity.SuccessfulService;
import com.example.backend.mapper.ServiceRequestMapper;
import com.example.backend.mapper.ServiceResponseMapper;
import com.example.backend.mapper.SuccessfulServiceMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServiceResponseService {

    private final ServiceResponseMapper serviceResponseMapper;
    private final ServiceRequestMapper serviceRequestMapper;
    private final SuccessfulServiceMapper successfulServiceMapper;

    public ServiceResponseService(ServiceResponseMapper serviceResponseMapper,
                                   ServiceRequestMapper serviceRequestMapper,
                                   SuccessfulServiceMapper successfulServiceMapper) {
        this.serviceResponseMapper = serviceResponseMapper;
        this.serviceRequestMapper = serviceRequestMapper;
        this.successfulServiceMapper = successfulServiceMapper;
    }

    public List<ServiceResponse> findAll() {
        return serviceResponseMapper.findAll();
    }

    public List<ServiceResponse> findByRequestId(Integer requestId) {
        return serviceResponseMapper.findByRequestId(requestId);
    }

    public List<ServiceResponse> findByUserId(Integer userId) {
        return serviceResponseMapper.findByUserId(userId);
    }

    public ServiceResponse findById(Integer id) {
        return serviceResponseMapper.findByIdWithDetails(id);
    }

    public void create(ServiceResponse response) {
        response.setStatus(0);
        serviceResponseMapper.insert(response);
    }

    public int update(ServiceResponse response) {
        return serviceResponseMapper.update(response);
    }

    public int updateStatus(Integer id, Integer status) {
        int rows = serviceResponseMapper.updateStatus(id, status);
        //如果更新成功 并且 状态为1（接受），记录到成功服务表
        if (rows > 0 && status != null && status == 1) {
            recordSuccessfulService(id);
        }
        return rows;
    }

    public int delete(Integer id) {
        return serviceResponseMapper.delete(id);
    }

    private void recordSuccessfulService(Integer responseId) {
        //查询响应详情
        ServiceResponse sr = serviceResponseMapper.findByIdWithDetails(responseId);
        if (sr == null) return;

        Integer requestId = sr.getRequestId();
        Integer responseUserId = sr.getUserId();
        //查询需求详情
        ServiceRequest req = serviceRequestMapper.findByIdWithDetails(requestId);
        if (req == null) return;

        Integer requestUserId = req.getUserId();
        //检查是否已经存在
        int exist = successfulServiceMapper.countByRequestAndResponse(requestId, responseId);
        if (exist == 0) {
            SuccessfulService ss = new SuccessfulService();
            ss.setRequestId(requestId);
            ss.setRequestUserId(requestUserId);
            ss.setResponseId(responseId);
            ss.setResponseUserId(responseUserId);
            ss.setAcceptDate(LocalDate.now());
            successfulServiceMapper.insert(ss);
        }
    }
}
