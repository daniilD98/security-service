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

        try {
            kafkaTemplate.send(topic, key, event)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("CheckSecurityEvent sent successfully for requestId: {}, partition: {}",
                                    event.requestId(), result.getRecordMetadata().partition());
                        } else {
                            log.error("Failed to send CheckSecurityEvent for requestId: {}",
                                    event.requestId(), ex);
                        }
                    });
        } catch (Exception e) {
            log.error("Error while sending CheckSecurityEvent for requestId: {}",
                    event.requestId(), e);
        }
    }
}