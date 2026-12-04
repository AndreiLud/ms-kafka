package project.kafka.ticket.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic technicalTopic(@Value("${ticket.topics.technical}") String name) {
		return TopicBuilder.name(name).partitions(1).replicas(1).build();
	}

	@Bean
	public NewTopic financialTopic(@Value("${ticket.topics.financial}") String name) {
		return TopicBuilder.name(name).partitions(1).replicas(1).build();
	}

}
