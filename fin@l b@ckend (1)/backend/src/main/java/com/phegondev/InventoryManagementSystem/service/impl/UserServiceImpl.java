package com.phegondev.InventoryManagementSystem.service.impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.phegondev.InventoryManagementSystem.dto.LoginRequest;
import com.phegondev.InventoryManagementSystem.dto.RegisterRequest;
import com.phegondev.InventoryManagementSystem.dto.Response;
import com.phegondev.InventoryManagementSystem.dto.UserDTO;
import com.phegondev.InventoryManagementSystem.entity.User;
import com.phegondev.InventoryManagementSystem.enums.UserRole;
import com.phegondev.InventoryManagementSystem.exceptions.InvalidCredentialsException;
import com.phegondev.InventoryManagementSystem.exceptions.NotFoundException;
import com.phegondev.InventoryManagementSystem.repository.UserRepository;
import com.phegondev.InventoryManagementSystem.security.JwtUtils;
import com.phegondev.InventoryManagementSystem.service.UserService;

@Service
public class UserServiceImpl implements UserService {
	
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private JwtUtils jwtUtils;


	@Override
    public Response registerUser(RegisterRequest registerRequest) {
        log.info("Attempting to register new user with email: {}", registerRequest.getEmail());

        // Check for duplicate email before saving
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Registration failed: Email address already in use.");
        }

        // Check for duplicate phone number before saving
        if (userRepository.findByPhoneNumber(registerRequest.getPhoneNumber()).isPresent()) {
            throw new IllegalArgumentException("Registration failed: Phone number already in use.");
        }

        UserRole role = UserRole.USER;

        if (registerRequest.getRole() != null) {
            role=registerRequest.getRole();
        }

        User userToSave = new User();
        userToSave.setName(registerRequest.getName());
        userToSave.setEmail(registerRequest.getEmail());
        userToSave.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        userToSave.setPhoneNumber(registerRequest.getPhoneNumber());
        userToSave.setRole(role);

        userRepository.save(userToSave);

        Response response = new Response();
        response.setStatus(200);
        response.setMessage("user created successfully");
        return response;
    }

    @Override
    public Response loginUser(LoginRequest loginRequest) {
        log.info("Attempting to log in user with email: {}", loginRequest.getEmail());
        
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(()-> new NotFoundException("Email not Found"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("password does not match");
        }
        String token = jwtUtils.generateToken(user.getEmail());


        Response response = new Response();
        response.setStatus(200);
        response.setMessage("user logged in successfully");
        response.setRole(user.getRole());
        response.setToken(token);
        return response;
    }

    @Override
    public Response getAllUsers() {
        log.debug("Fetching all users.");
        
        List<User> users = userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        List<UserDTO> userDTOS = modelMapper.map(users, new TypeToken<List<UserDTO>>() {}.getType());

        userDTOS.forEach(userDTO -> userDTO.setTransactions(null));

       
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setUsers(userDTOS);
        return response;
    }

    @Override
    public User getCurrentLoggedInUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new NotFoundException("User Not Found"));

        user.setTransactions(null);

        return user;
    }

    @Override
    public Response updateUser(Long id, UserDTO userDTO) {
        log.info("Updating user with ID: {}", id);
        
        User existingUser = userRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("User Not Found"));

     

        if (userDTO.getEmail() != null) existingUser.setEmail(userDTO.getEmail());
        if (userDTO.getName() != null) existingUser.setName(userDTO.getName());
        if (userDTO.getPhoneNumber() != null) existingUser.setPhoneNumber(userDTO.getPhoneNumber());
        if (userDTO.getRole() != null) existingUser.setRole(userDTO.getRole());

        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }

        userRepository.save(existingUser);


        Response response = new Response();
        response.setStatus(200);
        response.setMessage("User Successfully updated");
        return response;
    }

    @Override
    public Response deleteUser(Long id) {
        log.warn("Attempting to delete user with ID: {}", id);
        
        userRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("User Not Found"));
        userRepository.deleteById(id);

 
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("User Successfully Deleted");
        return response;
    }

    @Override
    public Response getUserTransactions(Long id) {
        log.debug("Fetching transactions for user ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("User Not Found"));

        UserDTO userDTO = modelMapper.map(user, UserDTO.class);

   
        if (userDTO.getTransactions() != null) {
            userDTO.getTransactions().forEach(transactionDTO -> {
                transactionDTO.setUser(null);
                transactionDTO.setSupplier(null);
            });
        }

        
        Response response = new Response();
        response.setStatus(200);
        response.setMessage("success");
        response.setUser(userDTO);
        return response;
    }
}