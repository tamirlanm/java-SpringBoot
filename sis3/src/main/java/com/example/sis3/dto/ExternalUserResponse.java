package com.example.sis3.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalUserResponse(
        Long id,
        String name,
        String email,
        Boolean fallback
) {
}