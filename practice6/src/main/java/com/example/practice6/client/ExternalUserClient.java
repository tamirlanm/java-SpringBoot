package com.example.practice6.client;

import com.example.practice6.dto.ExternalUserDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ExternalUserClient {

    private final RestClient restClient;

    public ExternalUserClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public ExternalUserDto getUserById(Long id) {

        return restClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .body(ExternalUserDto.class);
    }
}
