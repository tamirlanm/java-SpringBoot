package com.example.practice6.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User information returned by our API")
public record UserResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "Leanne Graham")
        String name,

        @Schema(example = "Sincere@april.biz", nullable = true)
        String email,

        @Schema(
                description = "Source of the returned data",
                example = "EXTERNAL",
                allowableValues = {"EXTERNAL", "FALLBACK"}
        )
        String source

) {
}
