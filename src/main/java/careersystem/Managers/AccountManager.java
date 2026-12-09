package careersystem.Managers;


/*
 * name yunus
 * student id 2509986
 * handles registering logging in and logging out
 * keeps track of who is logged in
 */

import careersystem.DataObjects.CareerAdviser;
import careersystem.DataObjects.Role;
import careersystem.DataObjects.Student;
import careersystem.DataObjects.User;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

import java.util.ArrayList;
import java.util.List;

// handles registering logging in and logging out
public class AccountManager {
    // holds students and advisers together because they are both users
    // SWAP when the real databse is here
    private final List<User> users = new ArrayList<>();
    // null means nobody is logged in
    private User currentUser;

    public void register(String name, String email, String password, Role role) throws ValidationException {
    // if any of these fail no account is made
        Validator.checkNotBlank(name, "Name");
        Validator.checkEmail(email);
        Validator.checkPassword(password);
        if (findByEmail(email) != null) {
            throw new ValidationException("That email is already registered");
        }

        int newId = users.size() + 1;
        if (role == Role.STUDENT) {
            users.add(new Student(newId, name, email, password));
        } else {
            users.add(new CareerAdviser(newId, name, email, password));
        }
    }

    public User login(String email, String password) throws AuthenticationException {
        User user = findByEmail(email);
        if (user == null || !user.getPassword().equals(password)) {
            // same message for both so nobody can work out which emails have accounts

            throw new AuthenticationException("Email or password is incorrect");
        }
        currentUser = user;
        return user;
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    // goes through every user and gives back null if the email isnt found
    private User findByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }
}