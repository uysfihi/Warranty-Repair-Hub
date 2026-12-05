package org.example.warrantyrepairhub.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepairRequestDTO {

    @NotNull(message = "Product ID cannot be empty")
    private Long productId;

    @NotBlank(message = "Issue title cannot be empty")
    @Size(max = 100, message = "Issue title cannot exceed 100 characters")
    private String issueTitle;

    @NotBlank(message = "Issue description cannot be empty")
    @Size(max = 2000, message = "Issue description cannot exceed 2000 characters")
    private String issueDescription;

    private String imageUrl;
}
