package org.example.warrantyrepairhub.pojo.entity;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RepairRequest {
    private Long id;
    private Long userId;
    private Long productId;
    private String issueTitle;
    private String issueDescription;
    private String imageUrl;
    private String status = "PENDING";
    private String priority = "NORMAL";
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
