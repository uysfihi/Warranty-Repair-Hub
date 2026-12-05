package org.example.warrantyrepairhub.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.warrantyrepairhub.common.PageQueryParam;
import org.example.warrantyrepairhub.common.ProductQueryParam;
import org.example.warrantyrepairhub.common.WarrantyQueryParam;
import org.example.warrantyrepairhub.pojo.dto.WarrantySummaryDTO;
import org.example.warrantyrepairhub.pojo.entity.Product;

import java.util.List;

@Mapper
public interface ProductMapper {

    void insertProduct(Product product);

    List<Product> getProduct(@Param("param") ProductQueryParam productParam,
                             @Param("userId") Long userId);

    Product getProductById(@Param("id") Long id, @Param("userId") Long userId);

    int updateProduct(Product product);

    int deleteProduct(@Param("id") Long id, @Param("userId") Long userId);

    List<Product> getExpiringProducts(@Param("param") WarrantyQueryParam warrantyQueryParam,
                             @Param("userId") Long userId);

    List<Product> getExpiredProducts(@Param("param") PageQueryParam pageQueryParam,
                                     @Param("userId") Long userId);

    WarrantySummaryDTO getWarrantySummary(Long userId);
}
