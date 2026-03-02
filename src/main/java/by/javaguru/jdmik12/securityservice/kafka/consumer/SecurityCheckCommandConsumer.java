package by.javaguru.jdmik12.securityservice.kafka.consumer;

import by.javaguru.jdmik12.common.security.message.command.CheckSecurityCommand;
import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;
import by.javaguru.jdmik12.securityservice.service.SecurityCheckMockService;
import by.javaguru.jdmik12.securityservice.kafka.producer.SecurityCheckEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityCheckCommandConsumer {

    private final SecurityCheckMockService securityCheckMockService;
    private final SecurityCheckEventProducer eventProducer;

    @KafkaListener(topics = "${app.kafka.topics.security-check-command}", containerFactory = "kafkaListenerContainerFactory")
    public void consume(
            @Payload CheckSecurityCommand command,
            @Header(KafkaHeaders.RECEIVED_KEY) String key) {

        log.info("Received security check command for requestId: {}", command.requestId());

        try {
            CheckSecurityEvent event = securityCheckMockService.mockSecurityCheck(command);

            String topicKey = command.type().name().toLowerCase();
            eventProducer.sendEvent(key, event, topicKey);

            log.info("Sent security check response for requestId: {}", command.requestId());

        } catch (Exception e) {
            log.error("Failed to process security check command for requestId={}",
                    command.requestId(), e);

            CheckSecurityEvent errorEvent = CheckSecurityEvent.builder()
                    .withId(command.requestId())
                    .withRequestId(command.requestId())
                    .withIsPassed(false)
                    .build();
            String topicKey = command.type().name().toLowerCase();
            eventProducer.sendEvent(key, errorEvent, topicKey);
        }
    }
}