package com.alwayson.api.service;

import com.alwayson.api.model.User;
import com.alwayson.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * PRODUCTION BEST PRACTICE: Transactional Atomic Operation.
     * 
     * This method performs two database calls. If either one fails, 
     * the entire operation is rolled back, ensuring we never have a 
     * user in the database without their corresponding encryption keys.
     * @param user
     */
    @Transactional
    public void registerUserWithKeys(User user) {
        // 1. Save the basic user profile
        userRepository.save(user);
        System.out.println("[SERVICE] User profile saved for: " + user.getUsername());

        // 2. Generate and save encryption keys
        // Imagine this is a complex operation that might fail
        String publicKey = "PUB-" + UUID.randomUUID().toString();
        String privateKey = "PRIV-" + UUID.randomUUID().toString();
        
        userRepository.updateKeys(user.getUsername(), publicKey, privateKey);
        System.out.println("[SERVICE] Encryption keys initialized for: " + user.getUsername());

        // --- SIMULATED FAILURE SCENARIO ---
        // if (user.getUsername().equals("error-test")) {
        //     throw new RuntimeException("Simulated failure! User and Keys will be rolled back.");
        // }
    }
}
