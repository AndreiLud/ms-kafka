package project.kafka.ticket.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One event in the life of a ticket, such as its creation or its delivery to a Kafka topic.
 */
@Entity
@Table(name = "TICKET_HISTORY")
@JsonPropertyOrder({ "id", "ticketId", "status", "event", "occurredAt" })
public class TicketHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long ticketId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TicketStatus status;

	@Column(nullable = false, length = 500)
	private String event;

	@Column(nullable = false)
	private LocalDateTime occurredAt;

	protected TicketHistory() {
	}

	public TicketHistory(Long ticketId, TicketStatus status, String event) {
		this.ticketId = ticketId;
		this.status = status;
		this.event = event;
		this.occurredAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
	}

	public Long getId() {
		return id;
	}

	public Long getTicketId() {
		return ticketId;
	}

	public TicketStatus getStatus() {
		return status;
	}

	public String getEvent() {
		return event;
	}

	public LocalDateTime getOccurredAt() {
		return occurredAt;
	}

}
