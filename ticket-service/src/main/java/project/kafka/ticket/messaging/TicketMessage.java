package project.kafka.ticket.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "id", "nomeCliente", "descricao" })
public record TicketMessage(

		Long id,

		@JsonProperty("nomeCliente")
		String customerName,

		@JsonProperty("descricao")
		String description) {
}
