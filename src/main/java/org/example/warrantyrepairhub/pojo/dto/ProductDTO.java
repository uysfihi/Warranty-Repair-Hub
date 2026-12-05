package org.example.warrantyrepairhub.pojo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductDTO {

    @NotBlank(message = "Product name cannot be empty")
    private String name;

    @Size(max = 100)
    private String brand;

    @Size(max = 100)
    private String model;

    @NotBlank(message = "Product category cannot be empty")
    private String category;

    @Size(max = 100)
    private String serialNumber;

    @NotNull(message = "Product purchase date cannot be empty")
    private LocalDate purchaseDate;

    @NotNull(message = "Product purchase price cannot be empty")
    @DecimalMin("0.00")
    private BigDecimal purchasePrice;

    @NotBlank(message = "Currency cannot be empty")
    @Size(min = 3, max = 3)
    private String currency;

    @NotNull(message = "Start date cannot be empty")
    private LocalDate warrantyStartDate;

    @NotNull(message = "End date cannot be empty")
    private LocalDate warrantyEndDate;

    @Size(max = 1000)
    private String description;
}