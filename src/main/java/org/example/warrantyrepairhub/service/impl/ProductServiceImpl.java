package org.example.warrantyrepairhub.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.warrantyrepairhub.common.PageQueryParam;
import org.example.warrantyrepairhub.common.PageResult;
import org.example.warrantyrepairhub.common.ProductQueryParam;
import org.example.warrantyrepairhub.common.WarrantyQueryParam;
import org.example.warrantyrepairhub.exception.BusinessException;
import org.example.warrantyrepairhub.mapper.ProductMapper;
import org.example.warrantyrepairhub.mapper.RepairRequestMapper;
import org.example.warrantyrepairhub.pojo.dto.ProductDTO;
import org.example.warrantyrepairhub.pojo.dto.WarrantySummaryDTO;
import org.example.warrantyrepairhub.pojo.entity.Product;
import org.example.warrantyrepairhub.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RepairRequestMapper repairRequestMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProduct(ProductDTO productDTO, Long userId) {
        verifyDate(productDTO);
        Product product = convertToProduct(productDTO);
        product.setUserId(userId);
        productMapper.insertProduct(product);
    }

    @Override
    public PageResult<Product> getProduct(ProductQueryParam productParam, Long userId) {
        PageHelper.startPage(productParam.getPage(), productParam.getPageSize());
        List<Product> list = productMapper.getProduct(productParam, userId);

        PageInfo<Product> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());

    }

    @Override
    public Product getProductById(Long id, Long userId) {
        Product product = productMapper.getProductById(id, userId);

        if (product == null) {
            throw new BusinessException("Product not found");
        }

        return product;
    }

    @Override
    public Product updateProduct(Long id, ProductDTO productDTO, Long userId) {
        Product existingProduct = productMapper.getProductById(id, userId);

        if (existingProduct == null) {
            throw new BusinessException("Product not found");
        }

        verifyDate(productDTO);
        Product product = convertToProduct(productDTO);
        product.setId(id);
        product.setUserId(userId);

        productMapper.updateProduct(product);

        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long id, Long userId) {
        if(repairRequestMapper.countActiveRepairRequest(id, userId) > 0){
            throw new BusinessException("You can not delete a product that has active repair requests");
        }


        int row = productMapper.deleteProduct(id, userId);

        if(row == 0){
            throw new BusinessException("Product not found");
        }
    }

    @Override
    public PageResult<Product> getExpiredProducts(PageQueryParam pageQueryParam, Long userId) {
        PageHelper.startPage(pageQueryParam.getPage(), pageQueryParam.getPageSize());

        List<Product> productList = productMapper.getExpiredProducts(pageQueryParam, userId);
        PageInfo<Product> pageInfo = new PageInfo<>(productList);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public WarrantySummaryDTO getWarrantySummary(Long userId) {
        return productMapper.getWarrantySummary(userId);
    }

    @Override
    public PageResult<Product> getExpiringProducts(WarrantyQueryParam warrantyQueryParam, Long userId) {
        PageHelper.startPage(warrantyQueryParam.getPage(), warrantyQueryParam.getPageSize());

        List<Product> productList = productMapper.getExpiringProducts(warrantyQueryParam, userId);
        PageInfo<Product> pageInfo = new PageInfo<>(productList);

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    private void verifyDate(ProductDTO productDTO) {
        if(productDTO.getWarrantyEndDate().isBefore(productDTO.getWarrantyStartDate())){
            throw new BusinessException("Warranty end date cannot be before start date");
        }
    }

    public Product convertToProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setCategory(productDTO.getCategory());
        product.setPurchaseDate(productDTO.getPurchaseDate());
        product.setPurchasePrice(productDTO.getPurchasePrice());
        product.setCurrency(productDTO.getCurrency());
        product.setWarrantyStartDate(productDTO.getWarrantyStartDate());
        product.setWarrantyEndDate(productDTO.getWarrantyEndDate());
        product.setDescription(productDTO.getDescription());
        product.setBrand(productDTO.getBrand());
        product.setModel(productDTO.getModel());
        product.setSerialNumber(productDTO.getSerialNumber());
        return product;
    }
}
