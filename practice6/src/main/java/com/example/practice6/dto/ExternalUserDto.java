package com.example.practice6.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalUserDto(
        Long id,
        String name,
        String email
) {
}
