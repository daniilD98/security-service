package by.javaguru.jdmik12.securityservice.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("app.kafka.kafka-topics.security-check-command-topic")
public class SecurityCheckCommandTopicProperties {

    private String name;
    private Integer partitions;
    private Integer replicas;
    private Integer minInSyncReplicas;
}
