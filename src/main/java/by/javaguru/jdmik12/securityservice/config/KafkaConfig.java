package by.javaguru.jdmik12.securityservice.config;

import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.validation.ValidationException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.config.TopicConfig;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.json.JsonParseException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.nio.file.AccessDeniedException;
import java.util.Map;

@Configuration
public class KafkaConfig {

    public static final int BACKOFF_INTERVAL = 500;
    public static final int BACKOFF_ATTEMPTS = 5;
    private static final String DLT_SUFFIX = "-dlt";

    @Bean
    ConsumerFactory<String, Object> consumerFactory(KafkaProperties kafkaProperties) {

        var consumerProperties = kafkaProperties.buildConsumerProperties();
        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        consumerProperties.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);

        return new DefaultKafkaConsumerFactory<>(consumerProperties);
    }

    @Bean
    DefaultErrorHandler defaultErrorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        var errorHandler = new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafkaTemplate),
                new FixedBackOff(BACKOFF_INTERVAL, BACKOFF_ATTEMPTS)
        );

        errorHandler.addNotRetryableExceptions(
                IllegalArgumentException.class,
                IllegalStateException.class,
                ValidationException.class,
                JsonParseException.class,
                JsonMappingException.class,
                SerializationException.class,
                AccessDeniedException.class
        );

        return errorHandler;
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory,
            DefaultErrorHandler errorHandler) {

        var factory = new ConcurrentKafkaListenerContainerFactory<String, Object>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(errorHandler);

        return factory;
    }

    @Bean
    ProducerFactory<String, Object> producerFactory(KafkaProperties kafkaProperties) {
        kafkaProperties.getProducer().setKeySerializer(StringSerializer.class);
        kafkaProperties.getProducer().setValueSerializer(JsonSerializer.class);
        var producerProperties = kafkaProperties.buildProducerProperties();

        return new DefaultKafkaProducerFactory<>(producerProperties);
    }

    @Bean
    KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        var kafkaTemplate = new KafkaTemplate<>(producerFactory);
        kafkaTemplate.setObservationEnabled(true);

        return kafkaTemplate;
    }
    @Bean
    NewTopic securityCheckCommandTopic(SecurityCheckCommandTopicProperties securityCheckCommandTopicProperties) {
        return TopicBuilder
                .name(securityCheckCommandTopicProperties.getName())
                .partitions(securityCheckCommandTopicProperties.getPartitions())
                .replicas(securityCheckCommandTopicProperties.getReplicas())
                .configs(Map.of(
                        TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG,
                        String.valueOf(securityCheckCommandTopicProperties.getMinInSyncReplicas())))
                .build();
    }

    @Bean
    NewTopic securityDltTopic(SecurityCheckCommandTopicProperties securityCheckCommandTopicProperties) {
        return TopicBuilder
                .name(securityCheckCommandTopicProperties.getName() + DLT_SUFFIX)
                .partitions(securityCheckCommandTopicProperties.getPartitions())
                .replicas(securityCheckCommandTopicProperties.getReplicas())
                .configs(Map.of(
                        TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG,
                        String.valueOf(securityCheckCommandTopicProperties.getMinInSyncReplicas())))
                .build();
    }
}
