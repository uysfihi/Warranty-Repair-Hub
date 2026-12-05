package org.example.warrantyrepairhub.pojo.dto;

import lombok.Data;

@Data
public class WarrantySummaryDTO {

    private Long totalProducts;

    private Long activeWarranties;

    private Long expiringSoon;

    private Long expiredWarranties;
}