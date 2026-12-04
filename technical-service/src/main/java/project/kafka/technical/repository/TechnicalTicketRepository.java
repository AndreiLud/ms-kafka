package project.kafka.technical.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import project.kafka.technical.model.TechnicalTicket;

public interface TechnicalTicketRepository extends JpaRepository<TechnicalTicket, Long> {
}
