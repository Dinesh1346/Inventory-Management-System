package com.phegondev.InventoryManagementSystem.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.phegondev.InventoryManagementSystem.dto.ProductDTO;
import com.phegondev.InventoryManagementSystem.dto.Response;
import com.phegondev.InventoryManagementSystem.entity.Category;
import com.phegondev.InventoryManagementSystem.entity.Product;
import com.phegondev.InventoryManagementSystem.exceptions.NotFoundException;
import com.phegondev.InventoryManagementSystem.repository.CategoryRepository;
import com.phegondev.InventoryManagementSystem.repository.ProductRepository;
import com.phegondev.InventoryManagementSystem.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {


    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private CategoryRepository categoryRepository;


    @Override
    public Response saveProduct(ProductDTO productDTO) {
        log.info("Attempting to save new product: {}", productDTO.getName());

        // Check for duplicate name before saving
        checkDuplicateName(productDTO.getName(), null);

        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(()-> new NotFoundException("Category Not Found"));

        Product productToSave = new Product();
        productToSave.setName(productDTO.getName());
        productToSave.setPrice(productDTO.getPrice());
        productToSave.setStockQuantity(productDTO.getStockQuantity());
        productToSave.setCategory(category);

        productRepository.save(productToSave);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Product successfully saved");
        return response;
    }

    @Override
    public Response updateProduct(ProductDTO productDTO) {
        log.info("Attempting to update product with ID: {}", productDTO.getProductId());

        Product existingProduct = productRepository.findById(productDTO.getProductId())
                .orElseThrow(()-> new NotFoundException("Product Not Found"));

        // Check for duplicate name before updating, excluding the current product ID
        checkDuplicateName(productDTO.getName(), productDTO.getProductId());


        if (productDTO.getName() != null && !productDTO.getName().isBlank()){
            existingProduct.setName(productDTO.getName());
        }

        if (productDTO.getPrice() != null && productDTO.getPrice().compareTo(BigDecimal.ZERO) >=0){
            existingProduct.setPrice(productDTO.getPrice());
        }

        if (productDTO.getStockQuantity() != null && productDTO.getStockQuantity() >= 0){
            existingProduct.setStockQuantity(productDTO.getStockQuantity());
        }

        if (productDTO.getCategoryId() != null && productDTO.getCategoryId() > 0){
            Category category = categoryRepository.findById(productDTO.getCategoryId())
                    .orElseThrow(()-> new NotFoundException("Category Not Found"));
            existingProduct.setCategory(category);
        }

        productRepository.save(existingProduct);
 
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Product successfully Updated");
        return response;
    }

    private void checkDuplicateName(String name, Long currentProductId) {
        if (name != null && !name.isBlank()) {
            List<Product> existingProducts = productRepository.findByName(name);

            if (!existingProducts.isEmpty()) {

                boolean isDuplicate = existingProducts.stream()
                        .anyMatch(product -> {
                            return currentProductId == null || !product.getId().equals(currentProductId);
                        });

                if (isDuplicate) {
                    throw new IllegalArgumentException("Product already exists with this name.");
                }
            }
        }
    }


    @Override
    public Response getAllProducts() {
        log.debug("Fetching all products.");
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<ProductDTO> productDTOS = modelMapper.map(products, new TypeToken<List<ProductDTO>>() {}.getType());

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setProducts(productDTOS);
        return response;
    }

    @Override
    public Response getProductById(Long id) {
        log.debug("Fetching product by ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Product Not Found"));

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setProduct(modelMapper.map(product, ProductDTO.class));
        return response;
    }

    @Override
    public Response deleteProduct(Long id) {
        log.warn("Attempting to delete product with ID: {}", id);
        productRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Product Not Found"));
        productRepository.deleteById(id);
        
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Product successfully deleted");
        return response;
    }
}