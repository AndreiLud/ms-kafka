package project.kafka.ticket.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import project.kafka.ticket.dto.TicketRequest;
import project.kafka.ticket.exception.TicketNotFoundException;
import project.kafka.ticket.messaging.TicketProducer;
import project.kafka.ticket.model.Ticket;
import project.kafka.ticket.model.TicketHistory;
import project.kafka.ticket.model.TicketStatus;
import project.kafka.ticket.repository.TicketHistoryRepository;
import project.kafka.ticket.repository.TicketRepository;

@Service
public class TicketService {

	private static final Logger log = LoggerFactory.getLogger(TicketService.class);

	private final TicketRepository ticketRepository;
	private final TicketHistoryRepository historyRepository;
	private final TicketProducer producer;

	public TicketService(TicketRepository ticketRepository, TicketHistoryRepository historyRepository,
			TicketProducer producer) {
		this.ticketRepository = ticketRepository;
		this.historyRepository = historyRepository;
		this.producer = producer;
	}

	/**
	 * Stores the ticket and then publishes it. Each save commits on its own, so the message is only
	 * sent once the ticket exists in the database.
	 */
	public Ticket open(TicketRequest request) {
		Ticket ticket = new Ticket();
		ticket.setCustomerName(request.customerName());
		ticket.setEmail(request.email());
		ticket.setPhone(request.phone());
		ticket.setCategory(request.category());
		ticket.setDescription(request.description());
		ticket.setStatus(TicketStatus.ABERTO);
		ticket.setOpenedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));

		Ticket saved = ticketRepository.save(ticket);
		log.info("Ticket {} opened for {} with category {}", saved.getId(), saved.getCustomerName(),
				saved.getCategory());
		recordEvent(saved, "Ticket opened with category " + saved.getCategory());

		String topic = producer.topicFor(saved.getCategory());
		try {
			producer.send(saved).whenComplete((result, exception) -> {
				if (exception != null) {
					recordDeliveryFailure(saved, topic, exception);
				} else {
					log.info("Ticket {} delivered to topic {} partition {} offset {}", saved.getId(),
							result.getRecordMetadata().topic(), result.getRecordMetadata().partition(),
							result.getRecordMetadata().offset());
					recordEvent(saved, "Ticket forwarded to topic " + topic);
				}
			});
		} catch (RuntimeException exception) {
			// send() throws right away when the broker cannot be reached within max.block.ms
			recordDeliveryFailure(saved, topic, exception);
		}

		return saved;
	}

	public Ticket findById(Long id) {
		return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
	}

	public List<Ticket> findAll() {
		return ticketRepository.findAll();
	}

	public List<TicketHistory> findHistory(Long id) {
		if (!ticketRepository.existsById(id)) {
			throw new TicketNotFoundException(id);
		}
		return historyRepository.findByTicketIdOrderByIdAsc(id);
	}

	private void recordDeliveryFailure(Ticket ticket, String topic, Throwable exception) {
		log.error("Failed to send ticket {} to topic {}", ticket.getId(), topic, exception);
		recordEvent(ticket, "Failed to forward ticket to topic " + topic);
	}

	private void recordEvent(Ticket ticket, String event) {
		historyRepository.save(new TicketHistory(ticket.getId(), ticket.getStatus(), event));
	}

}
