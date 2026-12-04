package project.kafka.ticket.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import project.kafka.ticket.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
