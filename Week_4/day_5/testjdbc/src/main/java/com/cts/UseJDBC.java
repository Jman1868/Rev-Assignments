package com.cts;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class UseJDBC {

    public static void main(String[] args) throws SQLException {
        JavaUtil ju = new JavaUtil();

        try (Connection connection = ju.getConnection()) {
            System.out.println(connection);
        }

        List<UserDTO> users = ju.getAllUsers();
        System.out.println(users);

        UserDTO user = ju.getUserbyID(1);
        System.out.println(user);
    }
}
