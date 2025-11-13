package com.phegondev.InventoryManagementSystem.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.phegondev.InventoryManagementSystem.dto.Response;
import com.phegondev.InventoryManagementSystem.dto.TransactionDTO;
import com.phegondev.InventoryManagementSystem.dto.TransactionRequest;
import com.phegondev.InventoryManagementSystem.entity.Product;
import com.phegondev.InventoryManagementSystem.entity.Supplier;
import com.phegondev.InventoryManagementSystem.entity.Transaction;
import com.phegondev.InventoryManagementSystem.entity.User;
import com.phegondev.InventoryManagementSystem.enums.TransactionStatus;
import com.phegondev.InventoryManagementSystem.enums.TransactionType;
import com.phegondev.InventoryManagementSystem.exceptions.NameValueRequiredException;
import com.phegondev.InventoryManagementSystem.exceptions.NotFoundException;
import com.phegondev.InventoryManagementSystem.exceptions.InsufficientStockException; 
import com.phegondev.InventoryManagementSystem.repository.ProductRepository;
import com.phegondev.InventoryManagementSystem.repository.SupplierRepository;
import com.phegondev.InventoryManagementSystem.repository.TransactionRepository;
import com.phegondev.InventoryManagementSystem.service.TransactionService;
import com.phegondev.InventoryManagementSystem.service.UserService;

@Service
public class TransactionServiceImpl implements TransactionService {

  
    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);


    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private SupplierRepository supplierRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductRepository productRepository;


	@Override
    public Response restockInventory(TransactionRequest transactionRequest) {
        log.info("Processing inventory restock transaction.");

        Long productId = transactionRequest.getProductId();
        Long supplierId = transactionRequest.getSupplierId();
        Integer quantity = transactionRequest.getQuantity();

        
        if (quantity == null || quantity <= 0) {
            throw new NameValueRequiredException("Quantity must be a positive value.");
        }
        
        if (supplierId == null) throw new NameValueRequiredException("Supplier Id is Required");

        Product product = productRepository.findById(productId)
                .orElseThrow(()-> new NotFoundException("Product Not Found"));

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(()-> new NotFoundException("Supplier Not Found"));

        User user = userService.getCurrentLoggedInUser();

    
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
        
        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.PURCHASE);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setProduct(product);
        transaction.setUser(user);
        transaction.setSupplier(supplier);
        transaction.setTotalProducts(quantity);
        transaction.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        transaction.setDescription(transactionRequest.getDescription());
      
        transactionRepository.save(transaction);

      
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Transaction Made Successfully");
        return response;
    }

    @Override
    public Response sell(TransactionRequest transactionRequest) {
        log.info("Processing inventory sale transaction.");
        
        Long productId = transactionRequest.getProductId();
        Integer quantity = transactionRequest.getQuantity();

      
        if (quantity == null || quantity <= 0) {
            throw new NameValueRequiredException("Quantity must be a positive value.");
        }
        
        Product product = productRepository.findById(productId)
                .orElseThrow(()-> new NotFoundException("Product Not Found"));

        User user = userService.getCurrentLoggedInUser();

        //  Check if sufficient stock is available
        if (product.getStockQuantity() < quantity) {
            log.warn("Attempted sale of {} units of Product ID {} failed due to insufficient stock ({} available).", 
                     quantity, productId, product.getStockQuantity());
         
            throw new InsufficientStockException("Insufficient stock. Only " + product.getStockQuantity() + " units available.");
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

       
        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.SALE);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setProduct(product);
        transaction.setUser(user);
        // Note: Supplier is null for a standard sale transaction, which is fine.
        transaction.setTotalProducts(quantity);
        transaction.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        transaction.setDescription(transactionRequest.getDescription());

        transactionRepository.save(transaction);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Transaction Sold Successfully");
        return response;
    }



    @Override
    public Response getAllTransactions(int page, int size, String searchText) {
        log.debug("Fetching all transactions with pagination and search.");
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Transaction> transactionPage = transactionRepository.searchTransactions(searchText, pageable);

        List<TransactionDTO> transactionDTOS = modelMapper
                .map(transactionPage.getContent(), new TypeToken<List<TransactionDTO>>() {}.getType());

        transactionDTOS.forEach(transactionDTOItem -> {
            transactionDTOItem.setUser(null);
            transactionDTOItem.setProduct(null);
            transactionDTOItem.setSupplier(null);
        });

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setTransactions(transactionDTOS);
        response.setTotalPages(transactionPage.getTotalPages());
        response.setTotalElements(transactionPage.getTotalElements());
        return response;
    }

    @Override
    public Response getTransactionById(Long id) {
        log.debug("Fetching transaction by ID: {}", id);
        
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Transaction Not Found"));

        TransactionDTO transactionDTO = modelMapper.map(transaction, TransactionDTO.class);

        // removing the user transaction list to break circular reference
        if (transactionDTO.getUser() != null) {
            transactionDTO.getUser().setTransactions(null); 
        }

      
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setTransaction(transactionDTO);
        return response;
    }

    @Override
    public Response getAllTransactionByMonthAndYear(int month, int year) {
        log.debug("Fetching transactions by month: {} and year: {}", month, year);
        
       List<Transaction> transactions = transactionRepository.findAllByMonthAndYear(month, year);

        List<TransactionDTO> transactionDTOS = modelMapper
                .map(transactions, new TypeToken<List<TransactionDTO>>() {}.getType());

        transactionDTOS.forEach(transactionDTOItem -> {
            transactionDTOItem.setUser(null);
            transactionDTOItem.setProduct(null);
            transactionDTOItem.setSupplier(null);
        });

     
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setTransactions(transactionDTOS);
        return response;
    }

    @Override
    public Response updateTransactionStatus(Long transactionId, TransactionStatus transactionStatus) {
        log.info("Updating transaction ID {} status to {}", transactionId, transactionStatus);
        
        Transaction existingTransaction = transactionRepository.findById(transactionId)
                .orElseThrow(()-> new NotFoundException("Transaction Not Found"));

        existingTransaction.setStatus(transactionStatus);
        existingTransaction.setUpdatedAt(LocalDateTime.now());

        transactionRepository.save(existingTransaction);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("Transaction Status Successfully Updated");
        return response;
    }
}