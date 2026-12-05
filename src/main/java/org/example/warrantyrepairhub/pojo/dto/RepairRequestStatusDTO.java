package org.example.warrantyrepairhub.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RepairRequestStatusDTO {

    @NotBlank(message = "Status cannot be empty")
    private String status;
}