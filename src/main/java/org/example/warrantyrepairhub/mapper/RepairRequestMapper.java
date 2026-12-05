package org.example.warrantyrepairhub.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.warrantyrepairhub.common.RepairRequestQueryParam;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestListDTO;
import org.example.warrantyrepairhub.pojo.entity.RepairRequest;

import java.util.List;

@Mapper
public interface RepairRequestMapper {
    void insertRepairRequest(RepairRequest repairRequest);

    List<RepairRequestListDTO> getAllRepairRequestsAndProducts(@Param("param") RepairRequestQueryParam repairRequestQueryParam,
                                                               @Param("userId") Long userId);

    RepairRequestListDTO getRepairRequestById(@Param("id") Long id, @Param("userId") Long userId);

    int updateRepairRequestStatusById(@Param("rep") RepairRequestListDTO repairRequestListDTO, @Param("userId") Long userId);

    int deleteRepairRequestById(@Param("id") Long id, @Param("userId") Long userId);

    boolean existsActiveRepairRequest(@Param("productId") Long productId,
                                      @Param("userId") Long userId);

    int countActiveRepairRequest(@Param("productId") Long productId, @Param("userId") Long userId);

}
