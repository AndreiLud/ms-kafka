package project.kafka.financial.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import project.kafka.financial.dto.FinancialTicketUpdate;
import project.kafka.financial.model.FinancialTicket;
import project.kafka.financial.service.FinancialTicketService;

@RestController
@RequestMapping("/api/chamados/financeiro")
public class FinancialTicketController {

	private final FinancialTicketService ticketService;

	public FinancialTicketController(FinancialTicketService ticketService) {
		this.ticketService = ticketService;
	}

	@PutMapping("/{id}")
	public FinancialTicket update(@PathVariable Long id, @Valid @RequestBody FinancialTicketUpdate update) {
		return ticketService.update(id, update);
	}

	@GetMapping("/{id}")
	public FinancialTicket findById(@PathVariable Long id) {
		return ticketService.findById(id);
	}

	@GetMapping
	public List<FinancialTicket> findAll() {
		return ticketService.findAll();
	}

}
