package com.example.sis3.controller;

import com.example.sis3.client.ExternalUserClient;
import com.example.sis3.dto.ExternalUserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/external/users")
@Tag(
        name = "External API",
        description = "Resilient external REST client"
)
public class ExternalUserController {

    private final ExternalUserClient client;

    public ExternalUserController(ExternalUserClient client) {
        this.client = client;
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get external user",
            description = """
                    Calls an external API with timeouts,
                    retry, circuit breaker and fallback.
                    The fallback field indicates whether
                    the external service was unavailable.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "External user or fallback response",
                    useReturnTypeSchema = true
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid user ID",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "External user not found",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    public ExternalUserResponse getUser(
            @PathVariable Long id
    ) {

        if (id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User ID must be positive"
            );
        }

        return client.getUser(id);
    }
}