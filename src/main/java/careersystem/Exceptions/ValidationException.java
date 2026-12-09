package careersystem.Exceptions;


/*
 * name yunus
 * student id 2509986
 * error for when a user enters something invalid
 * like a blank name or a rating of 99
 */

public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }

}
