package by.javaguru.jdmik12.securityservice.config;

import by.javaguru.jdmik12.common.base.KafkaMessage;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map;

@Configuration
@EnableKafka
@RequiredArgsConstructor
public class KafkaConfig {

    private static final String DLT_SUFFIX = "-dlt";
    private static final long BACKOFF_INTERVAL = 1000;
    private static final int BACKOFF_MAX_ATTEMPTS = 3;

    private final SecurityCheckCommandTopicProperties topicProperties;

    @Bean
    public ProducerFactory<String, KafkaMessage> producerFactory(
            KafkaProperties kafkaProperties,
            MeterRegistry meterRegistry) {
        Map<String, Object> producerProperties = kafkaProperties.buildProducerProperties();
        DefaultKafkaProducerFactory<String, KafkaMessage> producerFactory =
                new DefaultKafkaProducerFactory<>(producerProperties);
        producerFactory.addListener(new MicrometerProducerListener<>(meterRegistry));
        return producerFactory;
    }

    @Bean
    public KafkaTemplate<String, KafkaMessage> kafkaTemplate(
            ProducerFactory<String, KafkaMessage> producerFactory) {
        KafkaTemplate<String, KafkaMessage> kafkaTemplate = new KafkaTemplate<>(producerFactory);
        kafkaTemplate.setObservationEnabled(true);
        return kafkaTemplate;
    }

    @Bean
    public ConsumerFactory<String, KafkaMessage> consumerFactory(KafkaProperties kafkaProperties) {
        Map<String, Object> consumerProperties = kafkaProperties.buildConsumerProperties();
        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        consumerProperties.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        return new DefaultKafkaConsumerFactory<>(consumerProperties);
    }

    @Bean
    public DefaultErrorHandler defaultErrorHandler(KafkaTemplate<String, KafkaMessage> kafkaTemplate) {
        return new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafkaTemplate,
                        (record, exception) -> new TopicPartition(
                                record.topic() + DLT_SUFFIX, record.partition())),
                new FixedBackOff(BACKOFF_INTERVAL, BACKOFF_MAX_ATTEMPTS)
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, KafkaMessage> kafkaListenerContainerFactory(
            ConsumerFactory<String, KafkaMessage> consumerFactory,
            DefaultErrorHandler errorHandler) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, KafkaMessage>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    @Bean
    public NewTopic securityCheckCommandTopic() {
        return TopicBuilder
                .name(topicProperties.getName())
                .partitions(topicProperties.getPartitions())
                .replicas(topicProperties.getReplicas())
                .build();
    }

    @Bean
    public NewTopic securityDltTopic() {
        return TopicBuilder
                .name(topicProperties.getName() + DLT_SUFFIX)
                .partitions(topicProperties.getPartitions())
                .replicas(topicProperties.getReplicas())
                .build();
    }
}