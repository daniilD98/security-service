package by.javaguru.jdmik12.securityservice.kafka.producer;

import by.javaguru.jdmik12.common.base.KafkaMessage;
import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityCheckEventProducer {

    private final KafkaTemplate<String, KafkaMessage> kafkaTemplate;

    public void sendEvent(String key, String replyTopic, CheckSecurityEvent event) {
        log.info("Sending event to replyTopic: {}, key: {}, requestId: {}",
                replyTopic, key, event.requestId());

        kafkaTemplate.send(replyTopic, key, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Event sent successfully to replyTopic: {}, partition: {}, offset: {}",
                                replyTopic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to send event to replyTopic: {}", replyTopic, ex);
                    }
                });
    }

}