package project.kafka.technical.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Payload read from the chamado-tecnico topic.
 */
public record TicketMessage(

		Long id,

		@JsonProperty("nomeCliente")
		String customerName,

		@JsonProperty("descricao")
		String description) {
}
