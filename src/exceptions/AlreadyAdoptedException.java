package exceptions;

/**
 * Custom exception thrown when an operation attempts to request or approve
 * adoption for a pet that has already been adopted.
 */
public class AlreadyAdoptedException extends Exception {

    public AlreadyAdoptedException(String message) {
        super(message);
    }
}
