package project.kafka.technical.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import project.kafka.technical.model.ConnectionType;

/**
 * Body of PUT /api/chamados/tecnico/{id}. Replaces the fields filled by the technical team.
 */
public record TechnicalTicketUpdate(

		@JsonProperty("tipoConexao")
		ConnectionType connectionType,

		@JsonProperty("velocidadeContratada")
		@Positive(message = "velocidadeContratada must be greater than zero")
		Integer contractedSpeed,

		@JsonProperty("velocidadeInformada")
		@PositiveOrZero(message = "velocidadeInformada must not be negative")
		Double reportedSpeed,

		@JsonProperty("possuiSinal")
		Boolean hasSignal,

		@JsonProperty("enderecoInstalacao")
		@Size(max = 255, message = "enderecoInstalacao must have at most 255 characters")
		String installationAddress,

		@JsonProperty("necessitaVisita")
		Boolean requiresVisit) {
}
