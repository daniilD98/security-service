package by.javaguru.jdmik12.securityservice.kafka.producer;

import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;
import by.javaguru.jdmik12.securityservice.config.KafkaTopicsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityCheckEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicsConfig topicsConfig;

    public void sendEvent(String key, CheckSecurityEvent event, String topicKey) {
        String topic = topicsConfig.getReplyTopics().get(topicKey);

        if (topic == null) {
            log.error("Topic not found for key: {}", topicKey);
            return;
        }

        kafkaTemplate.send(topic, key, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("CheckSecurityEvent sent successfully for requestId: {}, topic: {}, partition: {}",
                                event.requestId(), topicKey, result.getRecordMetadata().partition());
                    } else {
                        log.error("Failed to send CheckSecurityEvent for requestId: {}, topic: {}",
                                event.requestId(), topicKey, ex);
                    }
                });
    }
}