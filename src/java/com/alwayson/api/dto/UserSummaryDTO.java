package com.alwayson.api.dto;

/**
 * A lightweight DTO for public user listings.
 * Contains only non-sensitive identifying information.
 */
public record UserSummaryDTO(
    Long id,
    String username,
    String role
) {}
