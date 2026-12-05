package org.example.warrantyrepairhub.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.warrantyrepairhub.pojo.dto.DashboardSummaryDTO;

@Mapper
public interface DashboardMapper {

    DashboardSummaryDTO getAllDashboardSummary(Long userId);
}
