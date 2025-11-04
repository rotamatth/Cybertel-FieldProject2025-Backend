package cybertel.fieldproject.backend.exception;

/**
 * Exception thrown when a user attempts to authenticate with an invalid username or password.
 */
public class UserAuthenticationException extends RuntimeException {
    public UserAuthenticationException(String message) {
        super(message);
    }
}