package careersystem.DataObjects;
/*
 * name yunus
 * student id 2509986
 * a career adviser user
 * sends advisers to their own dashboard after they log in
 */


public class CareerAdviser extends User {

    public CareerAdviser(int userId, String name, String email, String password) {
        super(userId, name, email, password, Role.CAREER_ADVISER);
    }
    @Override
    public String getDashboardName() {
        return "AdviserDashboard";
    }
}