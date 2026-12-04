package project.kafka.financial.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import project.kafka.financial.service.FinancialTicketService;

@Component
public class FinancialTicketConsumer {

	private static final Logger log = LoggerFactory.getLogger(FinancialTicketConsumer.class);

	private final FinancialTicketService ticketService;

	public FinancialTicketConsumer(FinancialTicketService ticketService) {
		this.ticketService = ticketService;
	}

	@KafkaListener(topics = "${financial.topic}")
	public void consume(TicketMessage message) {
		log.info("Message received: ticket {} from {}", message.id(), message.customerName());
		ticketService.register(message);
	}

}
