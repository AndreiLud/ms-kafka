package project.kafka.technical.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(String message, List<String> errors) {

	public ErrorResponse(String message) {
		this(message, List.of());
	}

}
