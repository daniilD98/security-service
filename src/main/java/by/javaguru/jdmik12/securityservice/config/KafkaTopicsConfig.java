package by.javaguru.jdmik12.securityservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.kafka.reply-topics")
public class KafkaTopicsConfig {
    private Map<String, String> replyTopics;
}
