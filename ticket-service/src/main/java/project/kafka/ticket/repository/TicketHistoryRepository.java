package project.kafka.ticket.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import project.kafka.ticket.model.TicketHistory;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {

	List<TicketHistory> findByTicketIdOrderByIdAsc(Long ticketId);

}
