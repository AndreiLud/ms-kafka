package project.kafka.ticket.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import project.kafka.ticket.dto.TicketRequest;
import project.kafka.ticket.model.Ticket;
import project.kafka.ticket.model.TicketHistory;
import project.kafka.ticket.service.TicketService;

@RestController
@RequestMapping("/api/chamados")
public class TicketController {

	private final TicketService ticketService;

	public TicketController(TicketService ticketService) {
		this.ticketService = ticketService;
	}

	@PostMapping
	public ResponseEntity<Ticket> open(@Valid @RequestBody TicketRequest request) {
		Ticket ticket = ticketService.open(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(ticket.getId())
				.toUri();
		return ResponseEntity.created(location).body(ticket);
	}

	@GetMapping("/{id}")
	public Ticket findById(@PathVariable Long id) {
		return ticketService.findById(id);
	}

	@GetMapping
	public List<Ticket> findAll() {
		return ticketService.findAll();
	}

	@GetMapping("/{id}/historico")
	public List<TicketHistory> findHistory(@PathVariable Long id) {
		return ticketService.findHistory(id);
	}

}
