package org.example.warrantyrepairhub.service;

import org.example.warrantyrepairhub.pojo.dto.DashboardSummaryDTO;

public interface DashboardService {
    DashboardSummaryDTO getAllDashboardSummary(Long userId);
}
