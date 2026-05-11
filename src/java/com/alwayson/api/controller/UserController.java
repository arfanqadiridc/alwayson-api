package com.alwayson.api.controller;

import com.alwayson.api.dto.UserDetailDTO;
import com.alwayson.api.dto.UserSummaryDTO;
import com.alwayson.api.model.User;
import com.alwayson.api.repository.UserRepository;
import com.alwayson.api.service.UserService;
import com.alwayson.api.dto.UserRegistrationRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, UserService userService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * PRODUCTION BEST PRACTICE: Returns a lightweight summary.
     * Prevents leaking sensitive fields like passwords or keys to the public user list.
     * @return 
     */
    @GetMapping("/summary")
    public ResponseEntity<List<UserSummaryDTO>> getAllUserSummaries() {
        return ResponseEntity.ok(userRepository.findAllSummaries());
    }

    /**
     * PRODUCTION BEST PRACTICE: Returns full detail for a specific user.
     * Only returns the fields necessary for the admin/detail view.
     * @param id
     * @return 
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDetailDTO> getUserDetail(@PathVariable Long id) {
        return userRepository.findDetailById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Legacy endpoint for DM sidebar
    @GetMapping("/usernames")
    public ResponseEntity<List<String>> getAllUsernames() {
        return ResponseEntity.ok(userRepository.findAllUsernames());
    }

    /**
     * PRODUCTION BEST PRACTICE: Transactional User Registration.
     * Uses UserService to ensure atomicity of user creation and key generation.
     * @param request
     * @return 
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody UserRegistrationRequest request) {
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role() != null ? request.role() : "ROLE_USER");

        try {
            userService.registerUserWithKeys(user);
            return ResponseEntity.ok("User registered successfully with encryption keys.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Registration failed: " + e.getMessage());
        }
    }
}
