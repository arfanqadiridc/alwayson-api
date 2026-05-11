package com.alwayson.api.dto;

/**
 * DTO for user registration requests.
 */
public record UserRegistrationRequest(
    String username,
    String password,
    String role
) {}
