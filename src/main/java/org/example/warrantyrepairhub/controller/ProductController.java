package org.example.warrantyrepairhub.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.warrantyrepairhub.common.*;
import org.example.warrantyrepairhub.pojo.dto.ProductDTO;
import org.example.warrantyrepairhub.pojo.dto.WarrantySummaryDTO;
import org.example.warrantyrepairhub.pojo.entity.Product;
import org.example.warrantyrepairhub.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public Result addProduct(@Valid @RequestBody ProductDTO productDTO, HttpServletRequest httpServletRequest) {
        log.info("Add product: {}", productDTO);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        productService.addProduct(productDTO, userId);
        return Result.success();
    }

    @GetMapping
    public Result getProduct(@Valid ProductQueryParam productParam, HttpServletRequest httpServletRequest) {
        log.info("Get product: {}", productParam);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        PageResult<Product> pageResult = productService.getProduct(productParam, userId);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result getProductById(@PathVariable Long id,
                                 HttpServletRequest httpServletRequest) {
        log.info("Get product by id: {}", id);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        Product product = productService.getProductById(id, userId);
        return Result.success(product);
    }

    @PutMapping("/{id}")
    public Result updateProduct(@PathVariable Long id,
                                @Valid @RequestBody ProductDTO productDTO,
                                HttpServletRequest httpServletRequest) {
        log.info("Update product: {}", productDTO);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        Product newProduct = productService.updateProduct(id, productDTO, userId);
        return Result.success(newProduct);
    }

    @DeleteMapping("/{id}")
    public Result deleteProduct(@PathVariable Long id,
                                HttpServletRequest httpServletRequest) {
        log.info("Delete product: {}", id);
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        productService.deleteProduct(id, userId);
        return Result.success();
    }

    @GetMapping("/expiring")
    public Result getExpiringProducts(@Valid WarrantyQueryParam warrantyQueryParam,
                                      HttpServletRequest httpServletRequest) {
        log.info("Get expiring products");
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        PageResult<Product> productList = productService.getExpiringProducts(warrantyQueryParam, userId);
        return Result.success(productList);
    }

    @GetMapping("/expired")
    public Result getExpiredProducts(@Valid PageQueryParam pageQueryParam,
                                     HttpServletRequest httpServletRequest) {
        log.info("Get expired products");
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        PageResult<Product> productList = productService.getExpiredProducts(pageQueryParam, userId);
        return Result.success(productList);
    }

    @GetMapping("/warranty-summary")
    public Result getWarrantySummary(HttpServletRequest httpServletRequest) {
        log.info("Get warranty summary");
        Long userId = (Long) httpServletRequest.getAttribute("userId");
        WarrantySummaryDTO warrantySummaryDTO = productService.getWarrantySummary(userId);
        return Result.success(warrantySummaryDTO);
    }
}
