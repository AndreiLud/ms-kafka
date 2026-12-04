package project.kafka.technical.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the topic this service listens to, so it can start before ticket-service creates it.
 */
@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic technicalTopic(@Value("${technical.topic}") String name) {
		return TopicBuilder.name(name).partitions(1).replicas(1).build();
	}

}
