package project.kafka.financial.exception;

public class TicketNotFoundException extends RuntimeException {

	public TicketNotFoundException(Long id) {
		super("Financial ticket " + id + " not found");
	}

}
