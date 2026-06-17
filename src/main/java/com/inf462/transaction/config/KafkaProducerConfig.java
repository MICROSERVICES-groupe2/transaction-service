package com.inf462.transaction.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaProducerConfig {

    @Bean
    public NewTopic transactionTopic() {
        return TopicBuilder.name("transactions.created")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", String.valueOf(7 * 24 * 60 * 60 * 1000)) // 7 jours
                .build();
    }

    @Bean
    public NewTopic auditTopic() {
        return TopicBuilder.name("audit.event")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
