package org.example.warrantyrepairhub.service;

import jakarta.validation.Valid;
import org.example.warrantyrepairhub.common.PageResult;
import org.example.warrantyrepairhub.common.RepairRequestQueryParam;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestDTO;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestListDTO;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestStatusDTO;
import org.example.warrantyrepairhub.pojo.entity.RepairRequest;
import java.util.List;

public interface RepairRequestService {
    RepairRequest addRepairRequest(RepairRequestDTO repairRequestDTO, Long userId);

    PageResult<RepairRequestListDTO> getAllRepairRequestsAndProducts(@Valid RepairRequestQueryParam repairRequestQueryParam, Long userId);

    RepairRequestListDTO getRepairRequestById(Long id, Long userId);

    RepairRequestListDTO updateRepairRequestById(Long id, RepairRequestStatusDTO repairRequestStatusDTO, Long userId);

    void deleteRepairRequestById(Long id, Long userId);
}
