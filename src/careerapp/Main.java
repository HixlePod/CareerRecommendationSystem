package careerapp;
/* Delete once tyler actually does his stuf*/
// temporary class for trying things out the real GUI will replace it
public class Main {
    public static void main(String[] args) {
        AccountManager accounts = new AccountManager();

        try {
            accounts.register("Test Student", "student@example.com", "password1", Role.STUDENT);
            accounts.register("Test Adviser", "adviser@example.com", "password2", Role.CAREER_ADVISER);
            System.out.println("Registered 2 users");
            accounts.register("Copy", "student@example.com", "password3", Role.STUDENT);
        } catch (ValidationException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        try {
            User user = accounts.login("student@example.com", "password1");
            System.out.println(user.getName() + " goes to " + user.getDashboardName());
            user = accounts.login("adviser@example.com", "password2");
            System.out.println(user.getName() + " goes to " + user.getDashboardName());
            accounts.logout();
            accounts.login("student@example.com", "wrongpassword");
        } catch (AuthenticationException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }
}