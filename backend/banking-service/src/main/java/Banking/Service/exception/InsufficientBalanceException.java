package Banking.Service.exception;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(String accountNumber) {
        super("Not enough balance in account " + accountNumber);
    }
}
