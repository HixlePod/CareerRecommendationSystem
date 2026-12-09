package careersystem.Exceptions;
// when login attempt fails
public class AuthenticationException extends  Exception  {
    public AuthenticationException(String message) {
        super(message);
    }
}
