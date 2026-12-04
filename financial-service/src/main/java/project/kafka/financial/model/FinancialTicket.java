package project.kafka.financial.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Financial ticket. Id, customer name and description come from the Kafka message; the other fields
 * are filled later through the PUT endpoint.
 */
@Entity
@Table(name = "FINANCIAL_TICKET")
@JsonPropertyOrder({ "id", "nomeCliente", "descricao", "numeroFatura", "valorFatura", "dataVencimento",
		"dataPagamento", "formaPagamento" })
public class FinancialTicket {

	// Same id as the ticket in ticket-service, so it is not generated here
	@Id
	private Long id;

	@JsonProperty("nomeCliente")
	@Column(nullable = false)
	private String customerName;

	@JsonProperty("descricao")
	@Column(nullable = false, length = 2000)
	private String description;

	@JsonProperty("numeroFatura")
	private String invoiceNumber;

	@JsonProperty("valorFatura")
	@Column(precision = 12, scale = 2)
	private BigDecimal invoiceAmount;

	@JsonProperty("dataVencimento")
	private LocalDate dueDate;

	@JsonProperty("dataPagamento")
	private LocalDate paymentDate;

	@JsonProperty("formaPagamento")
	@Enumerated(EnumType.STRING)
	private PaymentMethod paymentMethod;

	protected FinancialTicket() {
	}

	public FinancialTicket(Long id, String customerName, String description) {
		this.id = id;
		this.customerName = customerName;
		this.description = description;
	}

	public Long getId() {
		return id;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getDescription() {
		return description;
	}

	public String getInvoiceNumber() {
		return invoiceNumber;
	}

	public void setInvoiceNumber(String invoiceNumber) {
		this.invoiceNumber = invoiceNumber;
	}

	public BigDecimal getInvoiceAmount() {
		return invoiceAmount;
	}

	public void setInvoiceAmount(BigDecimal invoiceAmount) {
		this.invoiceAmount = invoiceAmount;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public LocalDate getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(LocalDate paymentDate) {
		this.paymentDate = paymentDate;
	}

	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(PaymentMethod paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

}
