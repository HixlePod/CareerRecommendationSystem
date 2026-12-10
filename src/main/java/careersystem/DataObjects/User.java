package careersystem.DataObjects;

import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

/*
 * name yunus
 * student id 2509986
 * parent class for everyone who can log in
 * holds the name email password and role that students and advisers share
 */
public abstract class User {
    private int userId;
    private String name;
    private String email;
    private String password;
    // final so a student cant turn into an adviser
    private final Role role;


// only student and career adviser use this

    protected User(int userId, String name, String email, String password, Role role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    // student and adviser each give their own answer for this
    public abstract String getDashboardName();

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    // the setters below check the new value before changing anything
    public String getName() { return name; }
    public void setName(String name) throws ValidationException {
        Validator.checkNotBlank(name, "Name");
        this.name = name;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) throws ValidationException {
        Validator.checkEmail(email);
        this.email = email;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) throws ValidationException {
        Validator.checkPassword(password);
        this.password = password;
    }

    public Role getRole() { return role; }

    // overrides the normal toString so drop down boxes show the name and email
    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}