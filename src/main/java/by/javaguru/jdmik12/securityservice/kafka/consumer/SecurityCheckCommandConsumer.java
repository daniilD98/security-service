package by.javaguru.jdmik12.securityservice.kafka.consumer;

import by.javaguru.jdmik12.common.security.message.command.CheckSecurityCommand;
import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;
import by.javaguru.jdmik12.securityservice.kafka.producer.SecurityCheckEventProducer;
import by.javaguru.jdmik12.securityservice.service.SecurityCheckMockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityCheckCommandConsumer {

    private final SecurityCheckMockService securityCheckMockService;
    private final SecurityCheckEventProducer eventProducer;

    @KafkaListener(topics = "${app.kafka.topics.security-check-command}", containerFactory = "kafkaListenerContainerFactory")
    @Transactional
    public void consume(
            @Payload CheckSecurityCommand command,
            @Header(KafkaHeaders.RECEIVED_KEY) String key) {

        Long requestId = command.requestId();
        String topicKey = command.type().name().toLowerCase();

        log.info("Received security check command for requestId: {}", requestId);

        CheckSecurityEvent event = securityCheckMockService.mockSecurityCheck(command);

        eventProducer.sendEvent(key, event, topicKey);

        log.info("Sent security check response for requestId: {} to topic: {}",
                requestId, topicKey);
    }
}