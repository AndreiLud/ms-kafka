package project.kafka.technical.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import project.kafka.technical.service.TechnicalTicketService;

@Component
public class TechnicalTicketConsumer {

	private static final Logger log = LoggerFactory.getLogger(TechnicalTicketConsumer.class);

	private final TechnicalTicketService ticketService;

	public TechnicalTicketConsumer(TechnicalTicketService ticketService) {
		this.ticketService = ticketService;
	}

	@KafkaListener(topics = "${technical.topic}")
	public void consume(TicketMessage message) {
		log.info("Message received: ticket {} from {}", message.id(), message.customerName());
		ticketService.register(message);
	}

}
