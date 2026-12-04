package project.kafka.financial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import project.kafka.financial.model.PaymentMethod;

/**
 * Body of PUT /api/chamados/financeiro/{id}. Replaces the fields filled by the billing team.
 * Dates use the ISO format (yyyy-MM-dd). Size and digit limits match the database columns.
 */
public record FinancialTicketUpdate(

		@JsonProperty("numeroFatura")
		@Size(max = 255, message = "numeroFatura must have at most 255 characters")
		String invoiceNumber,

		@JsonProperty("valorFatura")
		@PositiveOrZero(message = "valorFatura must not be negative")
		@Digits(integer = 10, fraction = 2, message = "valorFatura must have at most 10 integer digits and 2 decimals")
		BigDecimal invoiceAmount,

		@JsonProperty("dataVencimento")
		LocalDate dueDate,

		@JsonProperty("dataPagamento")
		LocalDate paymentDate,

		@JsonProperty("formaPagamento")
		PaymentMethod paymentMethod) {
}
