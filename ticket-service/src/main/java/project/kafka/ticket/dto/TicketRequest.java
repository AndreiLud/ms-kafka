package project.kafka.ticket.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import project.kafka.ticket.model.Category;

/**
 * Body of POST /api/chamados. Status, id and opening date are set by the service.
 * Size limits match the database columns.
 */
public record TicketRequest(

		@JsonProperty("nomeCliente")
		@NotBlank(message = "nomeCliente is required")
		@Size(max = 255, message = "nomeCliente must have at most 255 characters")
		String customerName,

		@NotBlank(message = "email is required")
		@Email(message = "email must be a valid address")
		@Size(max = 255, message = "email must have at most 255 characters")
		String email,

		@JsonProperty("telefone")
		@NotBlank(message = "telefone is required")
		@Size(max = 255, message = "telefone must have at most 255 characters")
		String phone,

		@JsonProperty("categoria")
		@NotNull(message = "categoria is required (TECNICO or FINANCEIRO)")
		Category category,

		@JsonProperty("descricao")
		@NotBlank(message = "descricao is required")
		@Size(max = 2000, message = "descricao must have at most 2000 characters")
		String description) {
}
