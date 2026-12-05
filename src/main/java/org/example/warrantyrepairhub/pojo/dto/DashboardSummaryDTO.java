package org.example.warrantyrepairhub.pojo.dto;

import lombok.Data;

@Data
public class DashboardSummaryDTO {
    private Long totalProducts;

    private Long totalRepairRequests;

    private Long activeWarranties;

    private Long pendingRequests;

    private Long inProgressRequests;

    private Long completedRequests;

    private Long expiringSoon;

    private Long expiredWarranties;
}
