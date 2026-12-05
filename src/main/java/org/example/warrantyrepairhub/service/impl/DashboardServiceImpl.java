package org.example.warrantyrepairhub.service.impl;

import org.example.warrantyrepairhub.mapper.DashboardMapper;
import org.example.warrantyrepairhub.pojo.dto.DashboardSummaryDTO;
import org.example.warrantyrepairhub.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    @Override
    public DashboardSummaryDTO getAllDashboardSummary(Long userId) {
        return dashboardMapper.getAllDashboardSummary(userId);
    }
}
