package project.kafka.ticket.messaging;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import project.kafka.ticket.model.Category;
import project.kafka.ticket.model.Ticket;

@Component
public class TicketProducer {

	private static final Logger log = LoggerFactory.getLogger(TicketProducer.class);

	private final KafkaTemplate<String, TicketMessage> kafkaTemplate;
	private final String technicalTopic;
	private final String financialTopic;

	public TicketProducer(KafkaTemplate<String, TicketMessage> kafkaTemplate,
			@Value("${ticket.topics.technical}") String technicalTopic,
			@Value("${ticket.topics.financial}") String financialTopic) {
		this.kafkaTemplate = kafkaTemplate;
		this.technicalTopic = technicalTopic;
		this.financialTopic = financialTopic;
	}

	public String topicFor(Category category) {
		return switch (category) {
			case TECNICO -> technicalTopic;
			case FINANCEIRO -> financialTopic;
		};
	}

	public CompletableFuture<SendResult<String, TicketMessage>> send(Ticket ticket) {
		String topic = topicFor(ticket.getCategory());
		TicketMessage message = new TicketMessage(ticket.getId(), ticket.getCustomerName(), ticket.getDescription());
		log.info("Sending ticket {} to topic {}", ticket.getId(), topic);
		return kafkaTemplate.send(topic, String.valueOf(ticket.getId()), message);
	}

}
