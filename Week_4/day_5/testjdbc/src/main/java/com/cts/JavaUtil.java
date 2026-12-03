package com.cts;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (database layer) for the Users table.
 *
 * Demonstrates using BOTH classes:
 *   - User    (entity)  : mirrors the Users table. Used ONLY inside this class
 *                         when talking to the database (ResultSet <-> User).
 *   - UserDTO (DTO)     : what this class accepts from / returns to callers
 *                         such as UseJDBC. Callers never see User.
 *
 * Flow:
 *   READ  : DB -> ResultSet -> User (mapRow) -> UserDTO (toDTO) -> caller
 *   WRITE : caller -> UserDTO -> User (toEntity) -> PreparedStatement -> DB
 */
public class JavaUtil {
    private static final Dotenv DOTENV =
            Dotenv.configure().ignoreIfMissing().load();

    public Connection getConnection() throws SQLException {
        String dbURL = DOTENV.get("DB_URL");
        String dbUsername = DOTENV.get("DB_USER");
        String dbPassword = DOTENV.get("DB_PASSWORD");

        if (dbURL == null || dbUsername == null || dbPassword == null) {
            throw new SQLException("Set DB_URL, DB_USER, and DB_PASSWORD in .env.");
        }

        return DriverManager.getConnection(dbURL, dbUsername, dbPassword);
    }

    public List<UserDTO> getAllUsers() throws SQLException {
        String sql = "SELECT id, firstname, lastname, email FROM users";
        List<UserDTO> users = new ArrayList<UserDTO>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                 users.add(toDTO(mapRow(resultSet)));
            }
        }

        return users;
    }

    public UserDTO getUserbyID(long id) throws SQLException {
        String sql = "SELECT id, firstname, lastname, email FROM users WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return toDTO(mapRow(resultSet));
                }
            }
        }

        return null;
    }

    public void insertUser(UserDTO dto) throws SQLException {
        User user = toEntity(dto);
        String sql = "INSERT INTO users (firstname, lastname, email) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFirstname());
            statement.setString(2, user.getLastname());
            statement.setString(3, user.getEmail());
            statement.executeUpdate();
        }
    }

    public void updateRecord(UserDTO dto) throws SQLException {
        User user = toEntity(dto);
        String sql = "UPDATE users SET firstname = ?, lastname = ?, email = ? WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFirstname());
            statement.setString(2, user.getLastname());
            statement.setString(3, user.getEmail());
            statement.setLong(4, user.getId());
            statement.executeUpdate();
        }
    }

    public void deleteRecord(UserDTO dto) throws SQLException {
        User user = toEntity(dto);
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getId());
            statement.executeUpdate();
        }
    }


    public int addnumber(int num1, int num2){

        String sql = "{? = call add_numbers(?, ?)}"; 
        
        int result=0;
        try(

            Connection conn = getConnection();
            CallableStatement stmt =  conn.prepareCall(sql)

        ){
            stmt.registerOutParameter(1, Types.INTEGER);
            stmt.setInt(2, num1);
            stmt.setInt(3, num2);
            stmt.execute();

            result = stmt.getInt(1);
            System.out.println(result);
       
        }
        catch (SQLException e){

            e.printStackTrace();
        }


        return result;
    }


        public void printMetaData() {
        final String sql = "SELECT id, email, firstname, lastname FROM users WHERE id = 1";

        try (
            Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
        ) {
            try (ResultSet res = ps.executeQuery()) {
                ResultSetMetaData meta = res.getMetaData();
                int n = meta.getColumnCount();
                for(int i = 1; i <= n; i++) {
                    System.out.println("Column label: " + meta.getColumnLabel(i));
                    System.out.println("Column Name: " + meta.getColumnName(i));
                    System.out.println("Column Type: " + meta.getColumnTypeName(i));
                }
            } catch( SQLException e) {
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    private User mapRow(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getLong("id"),
                resultSet.getString("firstname"),
                resultSet.getString("lastname"),
                resultSet.getString("email"));
    }

    private UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail());
    }

    private User toEntity(UserDTO dto) {
        return new User(
                dto.getId(),
                dto.getFirstname(),
                dto.getLastname(),
                dto.getEmail());
    }
}

