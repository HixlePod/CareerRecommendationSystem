package careersystem.Managers;


/*
 * name yunus
 * student id 2509986
 * handles registering logging in and logging out
 * keeps track of who is logged in
 * accounts are now saved in the database using jimmys user api
 */

import careersystem.API.UserAPI;
import careersystem.DataObjects.CareerAdviser;
import careersystem.DataObjects.Role;
import careersystem.DataObjects.Student;
import careersystem.DataObjects.User;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.Utils.PasswordHasher;
import careersystem.Validator;

import java.sql.SQLException;

// handles registering logging in and logging out
public class AccountManager {
    // the users used to be kept in a list here but now they are saved in the database
    // null means nobody is logged in
    private User currentUser;

    public void register(String name, String email, String password, Role role)
            throws ValidationException, SQLException {
        // if any of these fail no account is made
        Validator.checkNotBlank(name, "Name");
        Validator.checkEmail(email);
        Validator.checkPassword(password);
        if (role == null) {
            throw new ValidationException("Choose a role");
        }
        if (UserAPI.findByEmail(email.trim()) != null) {
            throw new ValidationException("That email is already registered");
        }

        // the password is hashed so the real one is never saved
        String hashed = PasswordHasher.hash(password);
        // id is 0 for now because the database gives it the real one
        User user;
        if (role == Role.STUDENT) {
            user = new Student(0, name.trim(), email.trim(), hashed);
        } else {
            user = new CareerAdviser(0, name.trim(), email.trim(), hashed);
        }
        UserAPI.addUser(user);
    }

    public User login(String email, String password) throws AuthenticationException, SQLException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new AuthenticationException("Enter your email and password");
        }
        User user = UserAPI.findByEmail(email.trim());
        // checks the typed password against the hashed one in the database
        if (user == null || !PasswordHasher.verify(password, user.getPassword())) {
            // same message for both so nobody can work out which emails have accounts

            throw new AuthenticationException("Email or password is incorrect");
        }
        currentUser = user;
        return user;
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    // role based access
    // stops someone opening a screen that is not for their role
    public void checkRole(Role role) throws AuthenticationException {
        if (currentUser == null || currentUser.getRole() != role) {
            throw new AuthenticationException("You do not have access to this page");
        }
    }

    // they have to type their old password first so someone else cant change it
    public void changePassword(String oldPassword, String newPassword)
            throws AuthenticationException, ValidationException, SQLException {
        if (currentUser == null) {
            throw new AuthenticationException("You need to log in first");
        }
        if (oldPassword == null || !PasswordHasher.verify(oldPassword, currentUser.getPassword())) {
            throw new AuthenticationException("Current password is incorrect");
        }
        Validator.checkPassword(newPassword);
        String hashed = PasswordHasher.hash(newPassword);
        UserAPI.updatePassword(currentUser.getUserId(), hashed);
        currentUser.setPassword(hashed);
    }

    // deletes the logged in account and everything linked to it then logs out
    // the database removes their profile skills and shortlist as well
    public void deleteAccount() throws AuthenticationException, SQLException {
        if (currentUser == null) {
            throw new AuthenticationException("You need to log in first");
        }
        UserAPI.deleteUser(currentUser.getUserId());
        logout();
    }
}