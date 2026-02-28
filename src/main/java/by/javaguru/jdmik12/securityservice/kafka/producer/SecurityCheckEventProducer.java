package by.javaguru.jdmik12.securityservice.kafka.producer;

import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityCheckEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.relocation-event}")
    private String responseTopic;

    public void sendEvent(String key, CheckSecurityEvent event) {
        try {
            kafkaTemplate.send(responseTopic, key, event)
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