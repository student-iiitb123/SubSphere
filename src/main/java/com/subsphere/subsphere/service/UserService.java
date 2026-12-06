package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.UpdateUserRequest;
import com.subsphere.subsphere.dto.UserRegistrationRequest;
import com.subsphere.subsphere.dto.UserResponse;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.entity.UserRole;
import com.subsphere.subsphere.exception.DuplicateEmailException;
import com.subsphere.subsphere.exception.PlanNotFoundException;
import com.subsphere.subsphere.exception.UserNotFoundException;
import com.subsphere.subsphere.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.nio.file.attribute.UserPrincipalNotFoundException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public UserResponse registerUser(
            UserRegistrationRequest request) {
            String email = request.getEmail()
                       .trim()
                       .toLowerCase(Locale.ROOT);


            if(userRepository.existsByEmail(email)){
            throw new DuplicateEmailException("Email is already exist");
        }
            if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password cannot exceed 72 bytes");
        }

      String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);
        user.setPassword(hashedPassword);
        user.setRole(UserRole.CUSTOMER);
        user.setActive(true);

       User savedUser = userRepository.save(user);

       return  mapToResponse(savedUser);




    }


    public UserResponse getUserById(Long id) {

        Optional<User> user = userRepository.findById(id);
        if (!user.isPresent()) {
            throw new UserNotFoundException("User not found");
        }
        return mapToResponse(user.get());
    }

    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.
                stream()
                .map(this::mapToResponse)
                .toList();



    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        Optional<User> user = userRepository.findById(id);

        if(!user.isPresent()){
            throw new UserNotFoundException("user not found");
        }
        String email = request.
                getEmail().
                trim().
                toLowerCase();
        if(userRepository.existsByEmailAndIdNot(email,id)){
            throw new DuplicateEmailException("user already register");
        }

            user.get().setName(request.getName());
            user.get().setEmail(email);



        return mapToResponse(user.get());
    }
    public Page<UserResponse> getPaginatedUsers(int page, int size,String sortBy,String direction,boolean activeOnly) {


        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }
        Set<String> allowedFields = Set.of(
                "id", "name", "email", "createdAt"
        );

        if (sortBy == null || !allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sorting field");
        }
        // Step 1: Create Pageable object
        Sort sort;

        if ("asc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).ascending();
        } else if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).descending();
        } else {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(page,size,sort);
        // Step 2: Retrieve paginated users
        Page<User> users;

        if (activeOnly) {
            users = userRepository.findByActiveTrue(pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        // Step 3: Convert User entities into UserResponse
        Page<UserResponse> response = users.map(this::mapToResponse);
        // Step 4: Return result
        return response;
    }


    public Page<UserResponse> searchUsers(
            String keyword, int page, int size) {


        Pageable pageable = PageRequest.of(page,size);
        Page<User> user = userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword,keyword,pageable);
        Page<UserResponse> users = user.map(this::mapToResponse);
        return users;
    }
    @Transactional
    public void deactivateUser(Long id) {

        Optional<User> user = userRepository.findById(id);

        if (!user.isPresent()) {
            throw new UserNotFoundException("User not found");
        }

        user.get().setActive(false);
    }
}