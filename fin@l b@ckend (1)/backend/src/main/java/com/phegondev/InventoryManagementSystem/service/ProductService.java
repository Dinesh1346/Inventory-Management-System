package com.phegondev.InventoryManagementSystem.service;

import com.phegondev.InventoryManagementSystem.dto.ProductDTO;
import com.phegondev.InventoryManagementSystem.dto.Response;

public interface ProductService {
    
    Response saveProduct(ProductDTO productDTO);
    Response updateProduct(ProductDTO productDTO);
    Response getAllProducts();
    Response getProductById(Long id);
    Response deleteProduct(Long id);
}