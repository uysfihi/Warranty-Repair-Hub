package org.example.warrantyrepairhub.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.warrantyrepairhub.common.PageResult;
import org.example.warrantyrepairhub.common.RepairRequestQueryParam;
import org.example.warrantyrepairhub.exception.BusinessException;
import org.example.warrantyrepairhub.mapper.ProductMapper;
import org.example.warrantyrepairhub.mapper.RepairRequestMapper;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestDTO;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestListDTO;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestStatusDTO;
import org.example.warrantyrepairhub.pojo.entity.Product;
import org.example.warrantyrepairhub.pojo.entity.RepairRequest;
import org.example.warrantyrepairhub.service.RepairRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairRequestServiceImpl implements RepairRequestService {

    @Autowired
    private RepairRequestMapper repairRequestMapper;

    @Autowired
    private ProductMapper productMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public RepairRequest addRepairRequest(RepairRequestDTO repairRequestDTO, Long userId) {
        Product product = productMapper.getProductById(repairRequestDTO.getProductId(), userId);
        if(product==null){
            throw new BusinessException("Product not found");
        }

        if(repairRequestMapper.existsActiveRepairRequest(product.getId(), userId)){
            throw new BusinessException("Repair request with status 'PENDING' or 'IN_PROGRESS' already exists");
        }

        RepairRequest repairRequest = convertToRepairRequest(repairRequestDTO);
        repairRequest.setUserId(userId);

        LocalDateTime now = LocalDateTime.now().withNano(0);
        repairRequest.setCreatedAt(now);
        repairRequest.setUpdatedAt(now);
        repairRequestMapper.insertRepairRequest(repairRequest);

        return repairRequest;
    }


    private RepairRequest convertToRepairRequest(RepairRequestDTO repairRequestDTO) {
        RepairRequest repairRequest = new RepairRequest();
        repairRequest.setProductId(repairRequestDTO.getProductId());
        repairRequest.setIssueTitle(repairRequestDTO.getIssueTitle());
        repairRequest.setIssueDescription(repairRequestDTO.getIssueDescription());
        repairRequest.setImageUrl(repairRequestDTO.getImageUrl());

        return repairRequest;
    }


    @Override
    public PageResult<RepairRequestListDTO> getAllRepairRequestsAndProducts(RepairRequestQueryParam repairRequestQueryParam, Long userId) {
        String status = repairRequestQueryParam.getStatus();
        String priority = repairRequestQueryParam.getPriority();
        if(status != null && !status.equals("PENDING")
                && !status.equals("IN_PROGRESS") && !status.equals("COMPLETED")){
            throw new BusinessException("Invalid status");
        }

        if(priority != null && !priority.equals("LOW")
                && !priority.equals("NORMAL") && !priority.equals("HIGH")){
            throw new BusinessException("Invalid priority");
        }

        PageHelper.startPage(repairRequestQueryParam.getPage(), repairRequestQueryParam.getPageSize());

        List<RepairRequestListDTO> repairRequestListDTO = repairRequestMapper.getAllRepairRequestsAndProducts(repairRequestQueryParam, userId);

        PageInfo<RepairRequestListDTO> pageInfo = new PageInfo<>(repairRequestListDTO);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public RepairRequestListDTO getRepairRequestById(Long id, Long userId) {
        RepairRequestListDTO repairRequestListDTO = repairRequestMapper.getRepairRequestById(id, userId);

        if(repairRequestListDTO == null){
            throw new BusinessException("Repair request not found");
        }

        return repairRequestListDTO;
    }

    @Override
    public RepairRequestListDTO updateRepairRequestById(Long id,
                                                 RepairRequestStatusDTO repairRequestStatusDTO,
                                                 Long userId) {
        String newStatus = repairRequestStatusDTO.getStatus();

        if (!"PENDING".equals(newStatus)
                && !"IN_PROGRESS".equals(newStatus)
                && !"COMPLETED".equals(newStatus)) {
            throw new BusinessException("Invalid status");
        }

        RepairRequestListDTO repairRequestListDTO = getRepairRequestById(id, userId);

        String oldStatus = repairRequestListDTO.getStatus();

        if(oldStatus.equals(newStatus)){
            return repairRequestListDTO;
        }

        if(oldStatus.equals("PENDING") && !newStatus.equals("IN_PROGRESS")){
            throw new BusinessException("Next status must be 'IN_PROGRESS'");
        }
        if(oldStatus.equals("IN_PROGRESS") && !newStatus.equals("COMPLETED")){
            throw new BusinessException("Next status must be 'COMPLETED'");
        }
        if(oldStatus.equals("COMPLETED")){
            throw new BusinessException("The status cannot be changed any longer");
        }

        repairRequestListDTO.setId(id);
        repairRequestListDTO.setStatus(newStatus);
        repairRequestListDTO.setUpdatedAt(LocalDateTime.now().withNano(0));

        int row = repairRequestMapper.updateRepairRequestStatusById(
                repairRequestListDTO, userId
        );

        if (row == 0) {
            throw new BusinessException("Repair request not found");
        }

        return repairRequestListDTO;
    }

    @Override
    public void deleteRepairRequestById(Long id, Long userId) {
        int row = repairRequestMapper.deleteRepairRequestById(id, userId);

        if(row == 0){
            throw new BusinessException("Repair request not found");
        }
    }


}
