package org.example.warrantyrepairhub.pojo.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class RepairRequestListDTO {
    private Long id;
    private Long productId;

    private String productName;
    private String brand;
    private String model;
    private LocalDate warrantyEndDate;

    private String issueTitle;
    private String issueDescription;
    private String imageUrl;
    private String status;
    private String priority;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
