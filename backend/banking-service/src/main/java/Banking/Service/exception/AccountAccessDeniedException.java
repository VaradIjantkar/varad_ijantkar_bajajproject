package Banking.Service.exception;

public class AccountAccessDeniedException extends RuntimeException {

    public AccountAccessDeniedException() {
        super("You are not allowed to access this account");
    }
}
