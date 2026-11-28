package com.example.sis3.event;

import com.example.sis3.config.KafkaConfig;

import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AccountEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(AccountEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public AccountEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void publish(AccountCreatedEvent event) {

        try {
            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    KafkaConfig.ACCOUNT_TOPIC,
                    event.accountId().toString(),
                    message
            ).whenComplete((result, exception) -> {

                if (exception != null) {

                    log.error(
                            "Failed to publish event {}",
                            event.eventId(),
                            exception
                    );

                } else {

                    log.info(
                            "Published event {} for account {}",
                            event.eventId(),
                            event.accountId()
                    );
                }
            });

        } catch (Exception exception) {
            log.error("Event publishing failed", exception);
        }
    }
}