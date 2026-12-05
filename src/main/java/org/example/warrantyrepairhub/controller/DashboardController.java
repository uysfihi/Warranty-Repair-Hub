package org.example.warrantyrepairhub.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.warrantyrepairhub.common.Result;
import org.example.warrantyrepairhub.pojo.dto.DashboardSummaryDTO;
import org.example.warrantyrepairhub.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/summary")
    public Result getDashboardSummary(HttpServletRequest httpServletRequest) {
        log.info("Get Dashboard Summary");
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        DashboardSummaryDTO dashboardSummaryDTO = dashboardService.getAllDashboardSummary(userId);
        return Result.success(dashboardSummaryDTO);
    }
}
