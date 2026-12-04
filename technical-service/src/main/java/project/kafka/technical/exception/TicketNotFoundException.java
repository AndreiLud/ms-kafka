package project.kafka.technical.exception;

public class TicketNotFoundException extends RuntimeException {

	public TicketNotFoundException(Long id) {
		super("Technical ticket " + id + " not found");
	}

}
