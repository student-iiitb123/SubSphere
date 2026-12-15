package com.subsphere.subsphere.controller;

import com.subsphere.subsphere.dto.UpdateProfileRequest;
import com.subsphere.subsphere.dto.UpdateUserRequest;
import com.subsphere.subsphere.dto.UserRegistrationRequest;
import com.subsphere.subsphere.dto.UserResponse;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.security.CustomUserDetails;
import com.subsphere.subsphere.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/api/users/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {
        UserResponse user=  userService.registerUser(request);
          return ResponseEntity.status(HttpStatus.CREATED).body(user);


    }

    @GetMapping("/api/users/{id}")
    public ResponseEntity<UserResponse> findByID(@PathVariable long id){
         UserResponse user = userService.getUserById(id);
          return ResponseEntity.ok(user);
    }

    @GetMapping("/api/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> user =userService.getAllUsers();
        return ResponseEntity.ok(user);
    }

    @PutMapping("/api/users/{id}")
    public ResponseEntity<UserResponse> updateUser(
           @Valid @RequestBody
           UpdateUserRequest request, @PathVariable long id

    ) {
      UserResponse user =  userService.updateUser(id,request);
      return ResponseEntity.ok(user);


    }
    @GetMapping("/api/users/paginated")
    public ResponseEntity<Page<UserResponse>> getPaginatedUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "true") boolean activeOnly
    ) {
        Page<UserResponse> users = userService.getPaginatedUsers(
                page, size, sortBy, direction, activeOnly
        );

        return ResponseEntity.ok(users);
    }

    @GetMapping("/api/users/search")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam String keyword,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size

    ) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be blank");
        }

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        keyword = keyword.trim();
        // Call searchUsers() service method
     Page<UserResponse> user =  userService.searchUsers(keyword,page,size);

        // Return HTTP 200 OK
        return ResponseEntity.ok(user);

    }
    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<Void> deactivateUser(
            @PathVariable Long id) {

        userService.deactivateUser(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long id = userDetails.getId();

        UserResponse response = userService.getMyProfile(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {

        Long id = userDetails.getId();

        UserResponse response = userService.updateMyProfile(id, request);

        return ResponseEntity.ok(response);

    }
}
