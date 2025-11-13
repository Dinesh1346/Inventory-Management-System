package com.phegondev.InventoryManagementSystem.service.impl;

import com.phegondev.InventoryManagementSystem.dto.Response;
import com.phegondev.InventoryManagementSystem.dto.SupplierDTO;
import com.phegondev.InventoryManagementSystem.entity.Supplier;
import com.phegondev.InventoryManagementSystem.exceptions.NotFoundException;
import com.phegondev.InventoryManagementSystem.repository.SupplierRepository;
import com.phegondev.InventoryManagementSystem.service.SupplierService;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SupplierServiceImpl implements SupplierService {

   
    private static final Logger log = LoggerFactory.getLogger(SupplierServiceImpl.class);

    @Autowired
    private SupplierRepository supplierRepository;
    
    @Autowired
    private ModelMapper modelMapper;

	@Override
    public Response addSupplier(SupplierDTO supplierDTO) {
        log.info("Adding new supplier: {}", supplierDTO.getName());

        // 1. Check for duplicates before saving 
        checkDuplicateFields(supplierDTO.getEmail(), supplierDTO.getMobileNumber(), supplierDTO.getName(), null);

        Supplier supplierToSave = modelMapper.map(supplierDTO, Supplier.class);
        supplierRepository.save(supplierToSave);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Supplier added successfully");
        return response;
    }

    @Override
    public Response updateSupplier(Long id, SupplierDTO supplierDTO) {
        log.info("Updating supplier with ID: {}", id);

        Supplier existingSupplier = supplierRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Supplier Not Found"));

        // 2. Check for duplicates before updating 
        checkDuplicateFields(supplierDTO.getEmail(), supplierDTO.getMobileNumber(), supplierDTO.getName(), id);

        // Update Name and Address
        if (supplierDTO.getName() != null) existingSupplier.setName(supplierDTO.getName());
        if (supplierDTO.getAddress() != null) existingSupplier.setAddress(supplierDTO.getAddress());

        // Update Email and Mobile Number
        if (supplierDTO.getEmail() != null) existingSupplier.setEmail(supplierDTO.getEmail());
        if (supplierDTO.getMobileNumber() != null) existingSupplier.setMobileNumber(supplierDTO.getMobileNumber());

        supplierRepository.save(existingSupplier);

        
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Supplier Successfully Updated");
        return response;
    }

   
    private void checkDuplicateFields(String email, String mobileNumber, String name, Long currentSupplierId) {
        // 1. Check Email duplication 
        Optional<Supplier> emailSupplier = supplierRepository.findByEmail(email);
        if (emailSupplier.isPresent() && !emailSupplier.get().getId().equals(currentSupplierId)) {
            throw new IllegalArgumentException("Email address already exists for another supplier.");
        }

        // 2. Check Mobile Number duplication 
        Optional<Supplier> mobileSupplier = supplierRepository.findByMobileNumber(mobileNumber);
        if (mobileSupplier.isPresent() && !mobileSupplier.get().getId().equals(currentSupplierId)) {
            throw new IllegalArgumentException("Mobile number already exists for another supplier.");
        }

        // 3. Check Name duplication
        List<Supplier> suppliersWithSameName = supplierRepository.findByName(name);

        if (!suppliersWithSameName.isEmpty()) {
            // Check if any supplier with the same name is NOT the one currently being updated
            boolean isDuplicate = suppliersWithSameName.stream()
                    .anyMatch(supplier -> !supplier.getId().equals(currentSupplierId));

            if (isDuplicate) {
                throw new IllegalArgumentException("Supplier already exists with this name.");
            }
        }
    }


    @Override
    public Response getAllSuppliers() {
        log.debug("Fetching all suppliers.");
        List<Supplier> suppliers = supplierRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<SupplierDTO> supplierDTOS = modelMapper.map(suppliers, new TypeToken<List<SupplierDTO>>() {}.getType());
        
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setSuppliers(supplierDTOS);
        return response;
    }

    @Override
    public Response getSupplierById(Long id) {
        log.debug("Fetching supplier by ID: {}", id);
        Supplier supplier = supplierRepository.findById(id).orElseThrow(()-> new NotFoundException("Supplier Not Found"));
        SupplierDTO supplierDTO = modelMapper.map(supplier, SupplierDTO.class);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setSupplier(supplierDTO);
        return response;
    }

    @Override
    public Response deleteSupplier(Long id) {
        log.warn("Attempting to delete supplier with ID: {}", id);
        supplierRepository.findById(id).orElseThrow(()-> new NotFoundException("Supplier Not Found"));
        supplierRepository.deleteById(id);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Supplier Successfully Deleted");
        return response;
    }
}