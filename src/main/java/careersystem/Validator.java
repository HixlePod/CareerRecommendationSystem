package careersystem;


/*
 * name yunus
 * student id 2509986
 * checks names emails and passwords before they are used
 * bad input gets rejected with a message
 */

import careersystem.Exceptions.ValidationException;

// checks what the user typed before it is used or saved
public class Validator {

    public static void checkNotBlank(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
    }
    // a simple check that it has an @ and a dot
    public static void checkEmail(String email) throws ValidationException {
        checkNotBlank(email, "Email");
        if (!email.contains("@") || !email.contains(".")) {
            throw new ValidationException("Email must look like name@example.com");
        }
    }
    // password has to be 8 or more characters

    public static void checkPassword(String password) throws ValidationException {
        checkNotBlank(password, "Password");
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
    }
    // links can be left empty but if there is one it has to be a web address
    public static void checkLink(String link) throws ValidationException {
        if (link == null || link.isBlank()) {
            return;
        }
        if (!link.startsWith("http://") && !link.startsWith("https://")) {
            throw new ValidationException("Link must start with http:// or https://");
        }
    }
}