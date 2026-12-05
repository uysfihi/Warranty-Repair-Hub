package org.example.warrantyrepairhub.service;

import jakarta.validation.Valid;
import org.example.warrantyrepairhub.common.PageQueryParam;
import org.example.warrantyrepairhub.common.PageResult;
import org.example.warrantyrepairhub.common.ProductQueryParam;
import org.example.warrantyrepairhub.common.WarrantyQueryParam;
import org.example.warrantyrepairhub.pojo.dto.ProductDTO;
import org.example.warrantyrepairhub.pojo.dto.WarrantySummaryDTO;
import org.example.warrantyrepairhub.pojo.entity.Product;

import java.util.List;

public interface ProductService {

    void addProduct(ProductDTO productDTO, Long userId);

    PageResult<Product> getProduct(ProductQueryParam productParam, Long userId);

    Product getProductById(Long id, Long userId);

    Product updateProduct(Long id, ProductDTO productDTO, Long userId);

    void deleteProduct(Long id, Long userId);

    PageResult<Product> getExpiringProducts(WarrantyQueryParam warrantyQueryParam, Long userId);

    PageResult<Product> getExpiredProducts(@Valid PageQueryParam pageQueryParam, Long userId);

    WarrantySummaryDTO getWarrantySummary(Long userId);
}
