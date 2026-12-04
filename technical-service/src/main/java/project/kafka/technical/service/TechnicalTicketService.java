package project.kafka.technical.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import project.kafka.technical.dto.TechnicalTicketUpdate;
import project.kafka.technical.exception.TicketNotFoundException;
import project.kafka.technical.messaging.TicketMessage;
import project.kafka.technical.model.TechnicalTicket;
import project.kafka.technical.repository.TechnicalTicketRepository;

@Service
public class TechnicalTicketService {

	private static final Logger log = LoggerFactory.getLogger(TechnicalTicketService.class);

	private final TechnicalTicketRepository ticketRepository;

	public TechnicalTicketService(TechnicalTicketRepository ticketRepository) {
		this.ticketRepository = ticketRepository;
	}

	/**
	 * Stores a ticket received from Kafka. A redelivered message is ignored so it never overwrites
	 * data already filled by the technical team.
	 */
	@Transactional
	public void register(TicketMessage message) {
		if (message.id() == null) {
			log.warn("Message without ticket id ignored: {}", message);
			return;
		}
		if (ticketRepository.existsById(message.id())) {
			log.warn("Ticket {} is already registered, message ignored", message.id());
			return;
		}
		ticketRepository.save(new TechnicalTicket(message.id(), message.customerName(), message.description()));
		log.info("Ticket {} forwarded to the technical team", message.id());
	}

	@Transactional
	public TechnicalTicket update(Long id, TechnicalTicketUpdate update) {
		TechnicalTicket ticket = findById(id);
		ticket.setConnectionType(update.connectionType());
		ticket.setContractedSpeed(update.contractedSpeed());
		ticket.setReportedSpeed(update.reportedSpeed());
		ticket.setHasSignal(update.hasSignal());
		ticket.setInstallationAddress(update.installationAddress());
		ticket.setRequiresVisit(update.requiresVisit());
		log.info("Ticket {} updated by the technical team", id);
		return ticketRepository.save(ticket);
	}

	@Transactional(readOnly = true)
	public TechnicalTicket findById(Long id) {
		return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
	}

	@Transactional(readOnly = true)
	public List<TechnicalTicket> findAll() {
		return ticketRepository.findAll();
	}

}
