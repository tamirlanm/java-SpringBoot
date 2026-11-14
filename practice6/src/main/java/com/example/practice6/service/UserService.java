
package com.example.practice6.service;

import com.example.practice6.client.ExternalUserClient;
import com.example.practice6.dto.ExternalUserDto;
import com.example.practice6.dto.UserResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private static final Logger log =
            LoggerFactory.getLogger(UserService.class);

    private final ExternalUserClient externalUserClient;

    public UserService(ExternalUserClient externalUserClient) {
        this.externalUserClient = externalUserClient;
    }

    public UserResponse getUserById(Long id) {

        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User id must be greater than zero"
            );
        }

        try {

            ExternalUserDto user =
                    externalUserClient.getUserById(id);

            if (user == null) {
                return fallback(id);
            }

            return new UserResponse(
                    user.id(),
                    user.name(),
                    user.email(),
                    "EXTERNAL"
            );

        } catch (HttpClientErrorException.NotFound exception) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );

        } catch (ResourceAccessException |
                 HttpServerErrorException exception) {

            log.warn(
                    "External API unavailable for user {}: {}",
                    id,
                    exception.getMessage()
            );

            return fallback(id);

        } catch (RestClientException exception) {

            log.warn(
                    "Unexpected external API error for user {}",
                    id,
                    exception
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "External API returned an unexpected response"
            );
        }
    }

    private UserResponse fallback(Long id) {

        return new UserResponse(
                id,
                "User information unavailable",
                null,
                "FALLBACK"
        );
    }
}
