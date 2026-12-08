package careersystem;

import careersystem.API.CareerAPI;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        System.out.println("Hello world!");

        CareerAPI.addCareer("Software Engineering", "Software engineering does coding.");

        System.out.println(CareerAPI.getAllCareers());
    }
}