package org.example.warrantyrepairhub.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private Long userId;

    private String name;
    private String brand;
    private String model;
    private String category;
    private String serialNumber;

    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private String currency;

    private LocalDate warrantyStartDate;
    private LocalDate warrantyEndDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String description;
}
