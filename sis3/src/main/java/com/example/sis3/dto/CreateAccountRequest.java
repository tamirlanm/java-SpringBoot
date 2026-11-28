package com.example.sis3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(

        @NotBlank
        @Size(max = 100)
        String owner,

        @NotBlank
        @Pattern(
                regexp = "KZT|USD|EUR",
                message = "Currency must be KZT, USD or EUR"
        )
        String currency

) {
}