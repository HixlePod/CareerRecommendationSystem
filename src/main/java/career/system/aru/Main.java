package career.system.aru;

import career.system.aru.API.CareerAPI;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        System.out.println("Hello world!");

        CareerAPI.addCareer("Test", "This is a test Career.");
    }
}