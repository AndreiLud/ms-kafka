package project.kafka.financial.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import project.kafka.financial.model.FinancialTicket;

public interface FinancialTicketRepository extends JpaRepository<FinancialTicket, Long> {
}
