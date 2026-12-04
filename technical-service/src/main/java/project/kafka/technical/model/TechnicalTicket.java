package project.kafka.technical.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Technical ticket. Id, customer name and description come from the Kafka message; the other fields
 * are filled later through the PUT endpoint.
 */
@Entity
@Table(name = "TECHNICAL_TICKET")
@JsonPropertyOrder({ "id", "nomeCliente", "descricao", "tipoConexao", "velocidadeContratada",
		"velocidadeInformada", "possuiSinal", "enderecoInstalacao", "necessitaVisita" })
public class TechnicalTicket {

	// Same id as the ticket in ticket-service, so it is not generated here
	@Id
	private Long id;

	@JsonProperty("nomeCliente")
	@Column(nullable = false)
	private String customerName;

	@JsonProperty("descricao")
	@Column(nullable = false, length = 2000)
	private String description;

	@JsonProperty("tipoConexao")
	@Enumerated(EnumType.STRING)
	private ConnectionType connectionType;

	@JsonProperty("velocidadeContratada")
	private Integer contractedSpeed;

	@JsonProperty("velocidadeInformada")
	private Double reportedSpeed;

	@JsonProperty("possuiSinal")
	private Boolean hasSignal;

	@JsonProperty("enderecoInstalacao")
	private String installationAddress;

	@JsonProperty("necessitaVisita")
	private Boolean requiresVisit;

	protected TechnicalTicket() {
	}

	public TechnicalTicket(Long id, String customerName, String description) {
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

	public ConnectionType getConnectionType() {
		return connectionType;
	}

	public void setConnectionType(ConnectionType connectionType) {
		this.connectionType = connectionType;
	}

	public Integer getContractedSpeed() {
		return contractedSpeed;
	}

	public void setContractedSpeed(Integer contractedSpeed) {
		this.contractedSpeed = contractedSpeed;
	}

	public Double getReportedSpeed() {
		return reportedSpeed;
	}

	public void setReportedSpeed(Double reportedSpeed) {
		this.reportedSpeed = reportedSpeed;
	}

	public Boolean getHasSignal() {
		return hasSignal;
	}

	public void setHasSignal(Boolean hasSignal) {
		this.hasSignal = hasSignal;
	}

	public String getInstallationAddress() {
		return installationAddress;
	}

	public void setInstallationAddress(String installationAddress) {
		this.installationAddress = installationAddress;
	}

	public Boolean getRequiresVisit() {
		return requiresVisit;
	}

	public void setRequiresVisit(Boolean requiresVisit) {
		this.requiresVisit = requiresVisit;
	}

}
