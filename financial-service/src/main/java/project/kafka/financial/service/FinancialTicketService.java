package project.kafka.financial.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import project.kafka.financial.dto.FinancialTicketUpdate;
import project.kafka.financial.exception.TicketNotFoundException;
import project.kafka.financial.messaging.TicketMessage;
import project.kafka.financial.model.FinancialTicket;
import project.kafka.financial.repository.FinancialTicketRepository;

@Service
public class FinancialTicketService {

	private static final Logger log = LoggerFactory.getLogger(FinancialTicketService.class);

	private final FinancialTicketRepository ticketRepository;

	public FinancialTicketService(FinancialTicketRepository ticketRepository) {
		this.ticketRepository = ticketRepository;
	}

	/**
	 * Stores a ticket received from Kafka. A redelivered message is ignored so it never overwrites
	 * data already filled by the billing team.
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
		ticketRepository.save(new FinancialTicket(message.id(), message.customerName(), message.description()));
		log.info("Ticket {} forwarded to the billing team", message.id());
	}

	@Transactional
	public FinancialTicket update(Long id, FinancialTicketUpdate update) {
		FinancialTicket ticket = findById(id);
		ticket.setInvoiceNumber(update.invoiceNumber());
		ticket.setInvoiceAmount(update.invoiceAmount());
		ticket.setDueDate(update.dueDate());
		ticket.setPaymentDate(update.paymentDate());
		ticket.setPaymentMethod(update.paymentMethod());
		log.info("Ticket {} updated by the billing team", id);
		return ticketRepository.save(ticket);
	}

	@Transactional(readOnly = true)
	public FinancialTicket findById(Long id) {
		return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
	}

	@Transactional(readOnly = true)
	public List<FinancialTicket> findAll() {
		return ticketRepository.findAll();
	}

}
