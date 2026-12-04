package project.kafka.financial.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Payload read from the chamado-financeiro topic.
 */
public record TicketMessage(

		Long id,

		@JsonProperty("nomeCliente")
		String customerName,

		@JsonProperty("descricao")
		String description) {
}
