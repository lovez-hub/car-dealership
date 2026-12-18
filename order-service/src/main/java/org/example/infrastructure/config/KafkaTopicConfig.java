package org.example.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderSentForApprovalTopic() {
        return TopicBuilder.name("order.sent-for-approval")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderAssemblyResultTopic() {
        return TopicBuilder.name("order.assembly-result")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
