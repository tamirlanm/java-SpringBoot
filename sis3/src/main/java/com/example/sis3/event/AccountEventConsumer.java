package com.example.sis3.event;

import com.example.sis3.config.KafkaConfig;

import tools.jackson.databind.ObjectMapper;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AccountEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(AccountEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;

    public AccountEventConsumer(
            ObjectMapper objectMapper,
            JdbcTemplate jdbcTemplate
    ) {
        this.objectMapper = objectMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    @KafkaListener(
            topics = KafkaConfig.ACCOUNT_TOPIC,
            groupId = "account-audit-group"
    )
    public void consume(ConsumerRecord<String, String> record) {

        log.info("Received Kafka message: key={}", record.key());

        AccountCreatedEvent event;

        try {
            event = objectMapper.readValue(
                    record.value(),
                    AccountCreatedEvent.class
            );
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Invalid event JSON",
                    exception
            );
        }

        if (event == null ||
                event.eventId() == null ||
                event.accountId() == null ||
                event.accountId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid account event"
            );
        }

        if (!event.accountId().toString().equals(record.key())) {

            throw new IllegalArgumentException(
                    "Kafka key does not match account ID"
            );
        }

        int inserted = jdbcTemplate.update("""
                INSERT INTO processed_events
                    (event_id, account_id, event_type)
                VALUES (?, ?, ?)
                ON CONFLICT (event_id) DO NOTHING
                """,
                event.eventId(),
                event.accountId(),
                "AccountCreated"
        );

        if (inserted == 0) {

            log.info(
                    "Duplicate event ignored: {}",
                    event.eventId()
            );

            return;
        }

        log.info(
                "AccountCreated event processed: accountId={}, eventId={}",
                event.accountId(),
                event.eventId()
        );
    }
}