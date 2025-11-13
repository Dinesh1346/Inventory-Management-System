package com.phegondev.InventoryManagementSystem.service.impl;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.phegondev.InventoryManagementSystem.dto.CategoryDTO;
import com.phegondev.InventoryManagementSystem.dto.Response;
import com.phegondev.InventoryManagementSystem.entity.Category;
import com.phegondev.InventoryManagementSystem.exceptions.NotFoundException;
import com.phegondev.InventoryManagementSystem.repository.CategoryRepository;
import com.phegondev.InventoryManagementSystem.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public Response createCategory(CategoryDTO categoryDTO) {
        String categoryName = categoryDTO.getName();
        log.info("Creating new category: {}", categoryName);

        // Throw an exception for duplicates
        if (categoryRepository.existsByName(categoryName)) {
            log.warn("Attempt to create duplicate category name: {}", categoryName);
            throw new IllegalArgumentException("Category name '" + categoryName + "' already exists.");
        }

        Category categoryToSave = modelMapper.map(categoryDTO, Category.class);
        categoryRepository.save(categoryToSave);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Category created successfully");
        return response;
    }

    @Override
    public Response getAllCategories() {
        log.debug("Fetching all categories.");
        List<Category> categories = categoryRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        List<CategoryDTO> categoryDTOS = modelMapper.map(categories, new TypeToken<List<CategoryDTO>>() {}.getType());

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setCategories(categoryDTOS);
        return response;
    }

    @Override
    public Response getCategoryById(Long id) {
        log.debug("Fetching category by ID: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Category Not Found"));
        CategoryDTO categoryDTO = modelMapper.map(category, CategoryDTO.class);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setCategory(categoryDTO);
        return response;
    }

    @Override
    public Response updateCategory(Long id, CategoryDTO categoryDTO) {
        String newName = categoryDTO.getName();
        log.info("Updating category with ID: {} to new name: {}", id, newName);

        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Category Not Found"));

        // 🛑Throw an exception for duplicates on update
        Optional<Category> categoryWithNewName = categoryRepository.findByName(newName);

        if (categoryWithNewName.isPresent() && !categoryWithNewName.get().getId().equals(id)) {
            log.warn("Attempt to update category ID {} with duplicate name: {}", id, newName);
           
            throw new IllegalArgumentException("Another category already uses the name '" + newName + "'.");
        }

        // Proceed with update only if the name has changed
        if (!existingCategory.getName().equals(newName)) {
            existingCategory.setName(newName);
            categoryRepository.save(existingCategory);
        }

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Category Successfully Updated");
        return response;
    }

    @Override
    public Response deleteCategory(Long id) {
        log.warn("Attempting to delete category with ID: {}", id);
         categoryRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Category Not Found"));

        categoryRepository.deleteById(id);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Category Successfully Deleted");
        return response;
    }
}