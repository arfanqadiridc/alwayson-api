package com.alwayson.api.dto;

/**
 * A detailed DTO for administrative views.
 * Contains all user data except security credentials (passwords).
 */
public record UserDetailDTO(
    Long id,
    String username,
    String role,
    String publicKey
) {}
