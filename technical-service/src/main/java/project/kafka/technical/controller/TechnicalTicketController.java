package project.kafka.technical.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import project.kafka.technical.dto.TechnicalTicketUpdate;
import project.kafka.technical.model.TechnicalTicket;
import project.kafka.technical.service.TechnicalTicketService;

@RestController
@RequestMapping("/api/chamados/tecnico")
public class TechnicalTicketController {

	private final TechnicalTicketService ticketService;

	public TechnicalTicketController(TechnicalTicketService ticketService) {
		this.ticketService = ticketService;
	}

	@PutMapping("/{id}")
	public TechnicalTicket update(@PathVariable Long id, @Valid @RequestBody TechnicalTicketUpdate update) {
		return ticketService.update(id, update);
	}

	@GetMapping("/{id}")
	public TechnicalTicket findById(@PathVariable Long id) {
		return ticketService.findById(id);
	}

	@GetMapping
	public List<TechnicalTicket> findAll() {
		return ticketService.findAll();
	}

}
