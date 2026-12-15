package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.UpdateProfileRequest;
import com.subsphere.subsphere.dto.UpdateUserRequest;
import com.subsphere.subsphere.dto.UserRegistrationRequest;
import com.subsphere.subsphere.dto.UserResponse;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.entity.UserRole;
import com.subsphere.subsphere.exception.DuplicateEmailException;
import com.subsphere.subsphere.exception.UserNotFoundException;
import com.subsphere.subsphere.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import java.nio.charset.StandardCharsets;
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

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "Email is already registered");
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password cannot exceed 72 bytes");
        }

        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);
        user.setPassword(hashedPassword);
        user.setRole(UserRole.CUSTOMER);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(Long id) {

        Optional<User> user = userRepository.findById(id);

        if (!user.isPresent()) {
            throw new UserNotFoundException("User not found");
        }

        return mapToResponse(user.get());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserResponse updateUser(
            Long id, UpdateUserRequest request) {

        Optional<User> user = userRepository.findById(id);

        if (!user.isPresent()) {
            throw new UserNotFoundException("User not found");
        }

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException(
                    "Email is already registered");
        }

        user.get().setName(request.getName());
        user.get().setEmail(email);

        return mapToResponse(user.get());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getPaginatedUsers(
            int page,
            int size,
            String sortBy,
            String direction,
            boolean activeOnly) {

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
            throw new IllegalArgumentException(
                    "Invalid sorting field");
        }

        Sort sort;

        if ("asc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).ascending();
        } else if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).descending();
        } else {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> users;

        if (activeOnly) {
            users = userRepository.findByActiveTrue(pageable);
        } else {
            users = userRepository.findAll(pageable);
        }

        return users.map(this::mapToResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> searchUsers(
            String keyword, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        keyword, keyword, pageable);

        return users.map(this::mapToResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deactivateUser(Long id) {

        Optional<User> user = userRepository.findById(id);

        if (!user.isPresent()) {
            throw new UserNotFoundException("User not found");
        }

        user.get().setActive(false);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER') and #id == principal.id")
    public UserResponse getMyProfile(Long id) {

        Optional<User> user = userRepository.findById(id);

        if (!user.isPresent()) {
            throw new UserNotFoundException("User not found");
        }

        return mapToResponse(user.get());
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER') and #id == principal.id")
    public UserResponse updateMyProfile(
            Long id, UpdateProfileRequest request) {

        Optional<User> user = userRepository.findById(id);
        if(!user.isPresent()){
            throw new UserNotFoundException("User not found");
        }


        user.get().setName(request.getName());

        return mapToResponse(user.get());

    }
}