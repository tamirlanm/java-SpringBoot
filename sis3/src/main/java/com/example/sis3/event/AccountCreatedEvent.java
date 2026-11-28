package com.example.sis3.event;

import java.util.UUID;

public record AccountCreatedEvent(
        UUID eventId,
        Long accountId
) {
}