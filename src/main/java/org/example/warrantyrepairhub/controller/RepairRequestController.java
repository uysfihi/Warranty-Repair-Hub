package org.example.warrantyrepairhub.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.warrantyrepairhub.common.PageResult;
import org.example.warrantyrepairhub.common.RepairRequestQueryParam;
import org.example.warrantyrepairhub.common.Result;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestDTO;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestListDTO;
import org.example.warrantyrepairhub.pojo.dto.RepairRequestStatusDTO;
import org.example.warrantyrepairhub.pojo.entity.RepairRequest;
import org.example.warrantyrepairhub.service.RepairRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/repair-requests")
public class RepairRequestController {

    @Autowired
    private RepairRequestService repairRequestService;

    @PostMapping
    public Result addRepairRequest(@Valid @RequestBody RepairRequestDTO repairRequestDTO,
                                   HttpServletRequest httpServletRequest) {
        log.info("Add repair request");
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        RepairRequest repairRequest = repairRequestService.addRepairRequest(repairRequestDTO, userId);
        return Result.success(repairRequest);
    }

    @GetMapping
    public Result getAllRepairRequestsAndProducts(@Valid RepairRequestQueryParam repairRequestQueryParam,
                                                  HttpServletRequest httpServletRequest) {
        log.info("Get all repair requests page");
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        PageResult<RepairRequestListDTO> pageResult = repairRequestService.getAllRepairRequestsAndProducts(repairRequestQueryParam, userId);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result getRepairRequestById(@PathVariable Long id,
                                       HttpServletRequest httpServletRequest) {
        log.info("Get repair request by id {}", id);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        RepairRequestListDTO repairRequestListDTO = repairRequestService.getRepairRequestById(id, userId);
        return Result.success(repairRequestListDTO);
    }

    @PutMapping("/{id}/status")
    public Result updateRepairRequestById(@PathVariable Long id,
                                          @Valid @RequestBody RepairRequestStatusDTO  repairRequestStatusDTO,
                                          HttpServletRequest request) {
        log.info("Update repair request by id {}", id);
        Long userId = (Long) request.getAttribute("userId");
        RepairRequestListDTO repairRequestListDTO = repairRequestService.updateRepairRequestById(id, repairRequestStatusDTO, userId);
        return Result.success(repairRequestListDTO);
    }

    @DeleteMapping("/{id}")
    public Result deleteRepairRequestById(@PathVariable Long id,
                                          HttpServletRequest httpServletRequest) {
        log.info("Delete repair request by id {}", id);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        repairRequestService.deleteRepairRequestById(id, userId);
        return Result.success();
    }

}
